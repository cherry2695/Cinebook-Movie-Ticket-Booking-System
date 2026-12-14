package com.cinebook.service;

import com.cinebook.dto.movie.MovieDto;
import com.cinebook.dto.show.ShowDto;
import com.cinebook.dto.theatre.*;
import com.cinebook.entity.*;
import com.cinebook.entity.enums.SeatCategory;
import com.cinebook.entity.enums.ShowSeatStatus;
import com.cinebook.entity.enums.ShowStatus;
import com.cinebook.entity.enums.TheatreType;
import com.cinebook.exception.BadRequestException;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TheatreService {

    private final TheatreRepository theatreRepository;
    private final CityRepository cityRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<TheatreDto> getTheatres(Long cityId, String cityName) {
        List<Theatre> theatres;
        if (cityId != null) {
            theatres = theatreRepository.findByCityIdActiveWithCity(cityId);
        } else if (cityName != null && !cityName.isBlank()) {
            theatres = theatreRepository.findByCityNameActiveWithCity(cityName.trim());
        } else {
            theatres = theatreRepository.findAllActiveWithCity();
        }
        return theatres.stream().map(t -> toDto(t, false)).toList();
    }

    @Transactional(readOnly = true)
    public List<TheatreDto> getAllTheatresForAdmin() {
        return theatreRepository.findAllWithCity().stream()
                .map(t -> toDto(t, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public TheatreDto getTheatreById(Long id) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with ID: " + id));
        return toDto(theatre, true);
    }

    @Transactional(readOnly = true)
    public List<ScreenDto> getTheatreScreens(Long theatreId) {
        if (!theatreRepository.existsById(theatreId)) {
            throw new ResourceNotFoundException("Theatre not found with ID: " + theatreId);
        }
        return screenRepository.findByTheatreIdOrderByNameAsc(theatreId).stream()
                .map(TheatreService::toScreenDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TheatreMoviesResponse getTheatreMovies(Long theatreId, LocalDate date) {
        TheatreDto theatreDto = getTheatreById(theatreId);
        List<Show> shows = showRepository.findActiveShowsByTheatre(theatreId, date);

        Map<Long, List<Show>> byMovie = new LinkedHashMap<>();
        Map<Long, Movie> movieMap = new LinkedHashMap<>();
        for (Show s : shows) {
            byMovie.computeIfAbsent(s.getMovie().getId(), k -> new ArrayList<>()).add(s);
            movieMap.putIfAbsent(s.getMovie().getId(), s.getMovie());
        }

        List<Long> showIds = shows.stream().map(Show::getId).toList();
        Map<Long, Long> availableMap = new HashMap<>();
        if (!showIds.isEmpty()) {
            for (Object[] row : showSeatRepository.countByShowIdsAndStatus(showIds, ShowSeatStatus.AVAILABLE)) {
                availableMap.put((Long) row[0], (Long) row[1]);
            }
        }

        List<TheatreMoviesResponse.MovieWithShowsDto> movieGroups = byMovie.entrySet().stream()
                .map(entry -> {
                    MovieDto movieDto = MovieService.toSimpleDto(movieMap.get(entry.getKey()));
                    List<ShowDto> showDtos = entry.getValue().stream().map(s -> {
                        BigDecimal starting = s.getSilverPrice().min(s.getGoldPrice()).min(s.getPlatinumPrice());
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
                                .availableSeats(availableMap.getOrDefault(s.getId(), 0L))
                                .totalSeats((long) s.getScreen().getSeatCapacity())
                                .status(s.getStatus())
                                .verified(s.getVerified())
                                .sourceName(s.getSourceName())
                                .build();
                    }).toList();
                    return TheatreMoviesResponse.MovieWithShowsDto.builder()
                            .movie(movieDto)
                            .shows(showDtos)
                            .build();
                })
                .toList();

        return TheatreMoviesResponse.builder()
                .theatre(theatreDto)
                .movies(movieGroups)
                .build();
    }

    @Transactional
    public TheatreDto createTheatre(TheatreRequest request) {
        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + request.getCityId()));

        if (theatreRepository.findByCityIdAndNameIgnoreCase(city.getId(), request.getName().trim()).isPresent()) {
            throw new ConflictException("A theatre with this name already exists in " + city.getName());
        }

        TheatreType type = request.getTheatreType() != null ? request.getTheatreType() : TheatreType.MULTIPLEX;
        String mapsUrl = (request.getGoogleMapsUrl() != null && !request.getGoogleMapsUrl().isBlank())
                ? request.getGoogleMapsUrl().trim()
                : buildGoogleMapsDirectionsUrl(request.getName(), request.getAddress(), city.getName());
        String imageUrl = (request.getImageUrl() != null && !request.getImageUrl().isBlank())
                ? request.getImageUrl().trim()
                : (type == TheatreType.SINGLE_SCREEN ? "/images/theatres/single-screen.svg" : "/images/theatres/multiplex.svg");

        Theatre theatre = Theatre.builder()
                .city(city)
                .state(city.getState())
                .name(request.getName().trim())
                .address(request.getAddress().trim())
                .locality(request.getLocality() != null ? request.getLocality().trim() : "Central")
                .theatreType(type)
                .facilities(request.getFacilities().trim())
                .contactInfo(request.getContactInfo().trim())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .googleMapsUrl(mapsUrl)
                .imageUrl(imageUrl)
                .sourceName("Admin Verified Entry")
                .lastVerifiedAt(LocalDateTime.now())
                .totalScreens(request.getTotalScreens() != null ? request.getTotalScreens() : (type == TheatreType.SINGLE_SCREEN ? 1 : 3))
                .active(request.getActive() != null ? request.getActive() : true)
                .operationalStatus("OPERATIONAL")
                .build();
        theatre = theatreRepository.save(theatre);
        return toDto(theatre, true);
    }

    @Transactional
    public TheatreDto updateTheatre(Long id, TheatreRequest request) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with ID: " + id));
        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + request.getCityId()));

        theatre.setCity(city);
        theatre.setState(city.getState());
        theatre.setName(request.getName().trim());
        theatre.setAddress(request.getAddress().trim());
        if (request.getLocality() != null && !request.getLocality().isBlank()) {
            theatre.setLocality(request.getLocality().trim());
        }
        if (request.getTheatreType() != null) {
            theatre.setTheatreType(request.getTheatreType());
        }
        theatre.setFacilities(request.getFacilities().trim());
        theatre.setContactInfo(request.getContactInfo().trim());
        theatre.setLatitude(request.getLatitude());
        theatre.setLongitude(request.getLongitude());
        theatre.setGoogleMapsUrl(
                request.getGoogleMapsUrl() != null && !request.getGoogleMapsUrl().isBlank()
                        ? request.getGoogleMapsUrl().trim()
                        : buildGoogleMapsDirectionsUrl(request.getName(), request.getAddress(), city.getName())
        );
        if (request.getImageUrl() != null && !request.getImageUrl().isBlank()) {
            theatre.setImageUrl(request.getImageUrl().trim());
        }
        theatre.setLastVerifiedAt(LocalDateTime.now());
        if (request.getTotalScreens() != null) {
            theatre.setTotalScreens(request.getTotalScreens());
        }
        if (request.getActive() != null) {
            theatre.setActive(request.getActive());
        }
        return toDto(theatreRepository.save(theatre), true);
    }

    @Transactional
    public void deleteTheatre(Long id) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with ID: " + id));
        if (showRepository.existsByTheatreIdAndStatus(id, ShowStatus.ACTIVE)) {
            throw new ConflictException("Cannot delete theatre while active shows are scheduled.");
        }
        theatreRepository.delete(theatre);
    }

    @Transactional
    public ScreenDto addScreen(Long theatreId, ScreenRequest request) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with ID: " + theatreId));
        if (screenRepository.findByTheatreIdAndNameIgnoreCase(theatreId, request.getName().trim()).isPresent()) {
            throw new ConflictException("Screen name already exists in this theatre.");
        }

        int capacity = request.getRowsCount() * request.getSeatsPerRow();
        Screen screen = Screen.builder()
                .theatre(theatre)
                .name(request.getName().trim())
                .seatCapacity(capacity)
                .layoutConfig(serializeLayout(request))
                .build();
        screen = screenRepository.save(screen);

        generateSeatsForScreen(screen, request);
        List<Screen> screens = screenRepository.findByTheatreIdOrderByNameAsc(theatreId);
        theatre.setTotalScreens(screens.size());
        theatreRepository.save(theatre);

        return toScreenDto(screen);
    }

    @Transactional
    public ScreenDto updateScreen(Long screenId, ScreenRequest request) {
        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with ID: " + screenId));
        screen.setName(request.getName().trim());
        screen.setSeatCapacity(request.getRowsCount() * request.getSeatsPerRow());
        screen.setLayoutConfig(serializeLayout(request));
        screen = screenRepository.save(screen);

        if (!showRepository.existsByTheatreIdAndStatus(screen.getTheatre().getId(), ShowStatus.ACTIVE)) {
            seatRepository.deleteByScreenId(screenId);
            generateSeatsForScreen(screen, request);
        }
        return toScreenDto(screen);
    }

    public void generateSeatsForScreen(Screen screen, ScreenRequest req) {
        int rows = req.getRowsCount();
        int cols = req.getSeatsPerRow();
        int silverRows = req.getSilverRows() != null ? req.getSilverRows() : Math.max(1, rows / 4);
        int goldRows = req.getGoldRows() != null ? req.getGoldRows() : Math.max(1, rows / 3);
        int platinumRows = req.getPlatinumRows() != null && req.getPlatinumRows() > 0
                ? req.getPlatinumRows()
                : (req.getPremiumRows() != null && req.getPremiumRows() > 0 ? req.getPremiumRows() : Math.max(1, rows - silverRows - goldRows));
        int aisleAfter = req.getAisleAfterColumn() != null ? req.getAisleAfterColumn() : cols / 2;

        if (silverRows + goldRows > rows) {
            throw new BadRequestException("Silver + Gold rows cannot exceed total rows.");
        }

        List<Seat> seats = new ArrayList<>(rows * cols);
        for (int r = 0; r < rows; r++) {
            String rowLabel = String.valueOf((char) ('A' + r));
            SeatCategory category;
            if (r < silverRows) {
                category = SeatCategory.SILVER;
            } else if (r < silverRows + goldRows) {
                category = SeatCategory.GOLD;
            } else if (r < silverRows + goldRows + platinumRows) {
                category = SeatCategory.PLATINUM;
            } else {
                category = SeatCategory.RECLINER;
            }

            for (int c = 1; c <= cols; c++) {
                seats.add(Seat.builder()
                        .screen(screen)
                        .rowLabel(rowLabel)
                        .seatNumber(c)
                        .seatCode(rowLabel + c)
                        .category(category)
                        .rowIndex(r)
                        .colIndex(c)
                        .aisleAfter(c == aisleAfter)
                        .active(true)
                        .build());
            }
        }
        seatRepository.saveAll(seats);
    }

    private String serializeLayout(ScreenRequest req) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "rowsCount", req.getRowsCount(),
                    "seatsPerRow", req.getSeatsPerRow(),
                    "silverRows", req.getSilverRows() != null ? req.getSilverRows() : 2,
                    "goldRows", req.getGoldRows() != null ? req.getGoldRows() : 3,
                    "platinumRows", req.getPlatinumRows() != null ? req.getPlatinumRows() : 2,
                    "reclinerRows", req.getReclinerRows() != null ? req.getReclinerRows() : 1,
                    "aisleAfterColumn", req.getAisleAfterColumn() != null ? req.getAisleAfterColumn() : 6
            ));
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    public static String buildGoogleMapsDirectionsUrl(String name, String address, String city) {
        String q = URLEncoder.encode(name + ", " + address + ", " + city, StandardCharsets.UTF_8);
        return "https://www.google.com/maps/search/?api=1&query=" + q;
    }

    public TheatreDto toDto(Theatre t, boolean includeScreens) {
        List<ScreenDto> screens = includeScreens
                ? screenRepository.findByTheatreIdOrderByNameAsc(t.getId()).stream()
                        .map(TheatreService::toScreenDto)
                        .toList()
                : null;
        long moviesCount = showRepository.countDistinctMovieByTheatreIdAndStatusAndShowDateGreaterThanEqual(
                t.getId(), ShowStatus.ACTIVE, LocalDate.now()
        );
        return TheatreDto.builder()
                .id(t.getId())
                .cityId(t.getCity().getId())
                .cityName(t.getCity().getName())
                .state(t.getState())
                .name(t.getName())
                .address(t.getAddress())
                .locality(t.getLocality())
                .theatreType(t.getTheatreType())
                .facilities(t.getFacilities())
                .contactInfo(t.getContactInfo())
                .latitude(t.getLatitude())
                .longitude(t.getLongitude())
                .googleMapsUrl(
                        t.getGoogleMapsUrl() != null
                                ? t.getGoogleMapsUrl()
                                : buildGoogleMapsDirectionsUrl(t.getName(), t.getAddress(), t.getCity().getName())
                )
                .imageUrl(t.getImageUrl() != null ? t.getImageUrl() : "/images/theatres/multiplex.svg")
                .sourceName(t.getSourceName())
                .lastVerifiedAt(t.getLastVerifiedAt())
                .totalScreens(t.getTotalScreens())
                .active(t.getActive())
                .operationalStatus(t.getOperationalStatus())
                .availableMoviesCount(moviesCount)
                .screens(screens)
                .build();
    }

    public static ScreenDto toScreenDto(Screen s) {
        return ScreenDto.builder()
                .id(s.getId())
                .theatreId(s.getTheatre().getId())
                .theatreName(s.getTheatre().getName())
                .name(s.getName())
                .seatCapacity(s.getSeatCapacity())
                .layoutConfig(s.getLayoutConfig())
                .build();
    }
}
