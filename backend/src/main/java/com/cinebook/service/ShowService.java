package com.cinebook.service;

import com.cinebook.dto.show.ShowDto;
import com.cinebook.dto.show.ShowRequest;
import com.cinebook.dto.show.ShowSeatDto;
import com.cinebook.dto.show.ShowSeatLayoutResponse;
import com.cinebook.entity.*;
import com.cinebook.entity.enums.SeatCategory;
import com.cinebook.entity.enums.ShowSeatStatus;
import com.cinebook.entity.enums.ShowStatus;
import com.cinebook.exception.BadRequestException;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.*;
import com.cinebook.security.CineBookUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;

    @Transactional(readOnly = true)
    public List<ShowDto> getFilteredShows(Long cityId, Long movieId, Long theatreId, LocalDate date) {
        return mapShowsWithAvailability(showRepository.findFilteredActiveShows(cityId, movieId, theatreId, date));
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getShowsByMovie(Long movieId, Long cityId, LocalDate date) {
        List<Show> shows = showRepository.findActiveShowsByMovie(movieId, cityId, date);
        return mapShowsWithAvailability(shows);
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getShowsByTheatre(Long theatreId, LocalDate date) {
        List<Show> shows = showRepository.findActiveShowsByTheatre(theatreId, date);
        return mapShowsWithAvailability(shows);
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getAllShowsForAdmin() {
        return mapShowsWithAvailability(showRepository.findAllDetailed());
    }

    @Transactional(readOnly = true)
    public ShowDto getShowById(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with ID: " + showId));
        long available = showSeatRepository.countByShowIdAndStatus(showId, ShowSeatStatus.AVAILABLE);
        long total = show.getScreen().getSeatCapacity();
        return toDto(show, available, total);
    }

    @Transactional(readOnly = true)
    public ShowSeatLayoutResponse getShowSeats(Long showId) {
        ShowDto show = getShowById(showId);
        List<ShowSeat> showSeats = showSeatRepository.findByShowIdOrdered(showId);
        Long currentUserId = getOptionalCurrentUserId();
        LocalDateTime now = LocalDateTime.now();

        List<ShowSeatDto> seatDtos = showSeats.stream().map(ss -> {
            Seat seat = ss.getSeat();
            ShowSeatStatus effectiveStatus = ss.getStatus();
            boolean isExpiredLock = effectiveStatus == ShowSeatStatus.LOCKED
                    && ss.getLockExpiresAt() != null
                    && ss.getLockExpiresAt().isBefore(now);

            if (isExpiredLock) {
                effectiveStatus = ShowSeatStatus.AVAILABLE;
            }

            boolean lockedByMe = effectiveStatus == ShowSeatStatus.LOCKED
                    && currentUserId != null
                    && ss.getLockedByUser() != null
                    && ss.getLockedByUser().getId().equals(currentUserId);

            return ShowSeatDto.builder()
                    .showSeatId(ss.getId())
                    .seatId(seat.getId())
                    .rowLabel(seat.getRowLabel())
                    .seatNumber(seat.getSeatNumber())
                    .seatCode(seat.getSeatCode())
                    .category(seat.getCategory())
                    .rowIndex(seat.getRowIndex())
                    .colIndex(seat.getColIndex())
                    .aisleAfter(seat.getAisleAfter())
                    .status(effectiveStatus)
                    .price(ss.getPrice())
                    .lockedByCurrentUser(lockedByMe)
                    .lockExpiresAt(effectiveStatus == ShowSeatStatus.LOCKED ? ss.getLockExpiresAt() : null)
                    .build();
        }).toList();

        return ShowSeatLayoutResponse.builder()
                .show(show)
                .seats(seatDtos)
                .build();
    }

    @Transactional
    public ShowDto createShow(ShowRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + request.getMovieId()));
        Theatre theatre = theatreRepository.findById(request.getTheatreId())
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with ID: " + request.getTheatreId()));
        Screen screen = screenRepository.findById(request.getScreenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with ID: " + request.getScreenId()));

        if (!screen.getTheatre().getId().equals(theatre.getId())) {
            throw new BadRequestException("Selected screen does not belong to the selected theatre.");
        }

        LocalTime endTime = request.getEndTime() != null
                ? request.getEndTime()
                : request.getStartTime().plusMinutes(movie.getDurationMinutes() + 20L);

        if (!endTime.isAfter(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time.");
        }

        boolean overlaps = showRepository.existsOverlappingShow(
                screen.getId(), request.getShowDate(), request.getStartTime(), endTime, ShowStatus.ACTIVE, null
        );
        if (overlaps) {
            throw new ConflictException("Another active show overlaps this screen and time slot.");
        }

        BigDecimal platinum = request.getPlatinumPrice() != null ? request.getPlatinumPrice() : request.getPremiumPrice();
        BigDecimal recliner = request.getReclinerPrice() != null ? request.getReclinerPrice() : platinum.add(new BigDecimal("140.00"));

        Show show = Show.builder()
                .movie(movie)
                .theatre(theatre)
                .screen(screen)
                .showDate(request.getShowDate())
                .startTime(request.getStartTime())
                .endTime(endTime)
                .language(request.getLanguage().trim())
                .format(request.getFormat())
                .silverPrice(request.getSilverPrice())
                .goldPrice(request.getGoldPrice())
                .platinumPrice(platinum)
                .reclinerPrice(recliner)
                .premiumPrice(request.getPremiumPrice())
                .status(request.getStatus() != null ? request.getStatus() : ShowStatus.ACTIVE)
                .verified(true)
                .sourceName("Admin Verified Schedule")
                .build();
        show = showRepository.save(show);

        initializeShowSeats(show);
        long total = screen.getSeatCapacity();
        return toDto(show, total, total);
    }

    @Transactional
    public ShowDto updateShow(Long showId, ShowRequest request) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with ID: " + showId));
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + request.getMovieId()));
        Theatre theatre = theatreRepository.findById(request.getTheatreId())
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with ID: " + request.getTheatreId()));
        Screen screen = screenRepository.findById(request.getScreenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with ID: " + request.getScreenId()));

        if (!screen.getTheatre().getId().equals(theatre.getId())) {
            throw new BadRequestException("Selected screen does not belong to the selected theatre.");
        }

        LocalTime endTime = request.getEndTime() != null
                ? request.getEndTime()
                : request.getStartTime().plusMinutes(movie.getDurationMinutes() + 20L);

        if (!endTime.isAfter(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time.");
        }

        if (request.getStatus() == ShowStatus.ACTIVE) {
            boolean overlaps = showRepository.existsOverlappingShow(
                    screen.getId(), request.getShowDate(), request.getStartTime(), endTime, ShowStatus.ACTIVE, showId
            );
            if (overlaps) {
                throw new ConflictException("Another active show overlaps this screen and time slot.");
            }
        }

        show.setMovie(movie);
        show.setTheatre(theatre);
        show.setScreen(screen);
        show.setShowDate(request.getShowDate());
        show.setStartTime(request.getStartTime());
        show.setEndTime(endTime);
        show.setLanguage(request.getLanguage().trim());
        show.setFormat(request.getFormat());
        BigDecimal platinum = request.getPlatinumPrice() != null ? request.getPlatinumPrice() : request.getPremiumPrice();
        BigDecimal recliner = request.getReclinerPrice() != null ? request.getReclinerPrice() : platinum.add(new BigDecimal("140.00"));
        show.setSilverPrice(request.getSilverPrice());
        show.setGoldPrice(request.getGoldPrice());
        show.setPlatinumPrice(platinum);
        show.setReclinerPrice(recliner);
        show.setPremiumPrice(request.getPremiumPrice());
        if (request.getStatus() != null) {
            show.setStatus(request.getStatus());
        }
        show = showRepository.save(show);

        List<ShowSeat> showSeats = showSeatRepository.findByShowIdOrdered(showId);
        for (ShowSeat ss : showSeats) {
            if (ss.getStatus() == ShowSeatStatus.AVAILABLE) {
                ss.setPrice(priceForCategory(show, ss.getSeat().getCategory()));
            }
        }
        showSeatRepository.saveAll(showSeats);

        long available = showSeatRepository.countByShowIdAndStatus(showId, ShowSeatStatus.AVAILABLE);
        return toDto(show, available, (long) screen.getSeatCapacity());
    }

    @Transactional
    public void cancelShow(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with ID: " + showId));
        show.setStatus(ShowStatus.CANCELLED);
        showRepository.save(show);
    }

    public void initializeShowSeats(Show show) {
        List<Seat> seats = seatRepository.findByScreenIdAndActiveTrueOrderByRowIndexAscColIndexAsc(show.getScreen().getId());
        List<ShowSeat> showSeats = new ArrayList<>(seats.size());
        for (Seat seat : seats) {
            showSeats.add(ShowSeat.builder()
                    .show(show)
                    .seat(seat)
                    .status(ShowSeatStatus.AVAILABLE)
                    .price(priceForCategory(show, seat.getCategory()))
                    .build());
        }
        showSeatRepository.saveAll(showSeats);
    }

    private BigDecimal priceForCategory(Show show, SeatCategory category) {
        return switch (category) {
            case SILVER -> show.getSilverPrice();
            case GOLD -> show.getGoldPrice();
            case PLATINUM -> show.getPlatinumPrice() != null ? show.getPlatinumPrice() : show.getPremiumPrice();
            case RECLINER -> show.getReclinerPrice() != null ? show.getReclinerPrice() : show.getPremiumPrice();
        };
    }

    private List<ShowDto> mapShowsWithAvailability(List<Show> shows) {
        if (shows.isEmpty()) {
            return List.of();
        }
        List<Long> showIds = shows.stream().map(Show::getId).toList();
        Map<Long, Long> availableMap = new HashMap<>();
        for (Object[] row : showSeatRepository.countByShowIdsAndStatus(showIds, ShowSeatStatus.AVAILABLE)) {
            availableMap.put((Long) row[0], (Long) row[1]);
        }
        return shows.stream()
                .map(s -> toDto(s, availableMap.getOrDefault(s.getId(), 0L), Long.valueOf(s.getScreen().getSeatCapacity())))
                .toList();
    }

    private Long getOptionalCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CineBookUserDetails details) {
            return details.getId();
        }
        return null;
    }

    public ShowDto toDto(Show s, Long availableSeats, Long totalSeats) {
        BigDecimal starting = s.getSilverPrice().min(s.getGoldPrice()).min(s.getPremiumPrice());
        return ShowDto.builder()
                .id(s.getId())
                .movieId(s.getMovie().getId())
                .movieTitle(s.getMovie().getTitle())
                .moviePosterUrl(s.getMovie().getPosterUrl())
                .theatreId(s.getTheatre().getId())
                .theatreName(s.getTheatre().getName())
                .theatreAddress(s.getTheatre().getAddress())
                .cityId(s.getTheatre().getCity().getId())
                .cityName(s.getTheatre().getCity().getName())
                .screenId(s.getScreen().getId())
                .screenName(s.getScreen().getName())
                .showDate(s.getShowDate())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .language(s.getLanguage())
                .format(s.getFormat())
                .silverPrice(s.getSilverPrice())
                .goldPrice(s.getGoldPrice())
                .platinumPrice(s.getPlatinumPrice())
                .reclinerPrice(s.getReclinerPrice())
                .premiumPrice(s.getPremiumPrice())
                .startingPrice(starting)
                .availableSeats(availableSeats)
                .totalSeats(totalSeats)
                .status(s.getStatus())
                .verified(s.getVerified())
                .sourceName(s.getSourceName())
                .build();
    }
}
