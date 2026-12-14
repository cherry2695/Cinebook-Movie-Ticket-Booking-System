package com.cinebook.service;

import com.cinebook.dto.theatre.ScreenDto;
import com.cinebook.dto.theatre.ScreenRequest;
import com.cinebook.dto.theatre.TheatreDto;
import com.cinebook.dto.theatre.TheatreRequest;
import com.cinebook.entity.City;
import com.cinebook.entity.Screen;
import com.cinebook.entity.Seat;
import com.cinebook.entity.Theatre;
import com.cinebook.entity.enums.SeatCategory;
import com.cinebook.entity.enums.ShowStatus;
import com.cinebook.exception.BadRequestException;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.CityRepository;
import com.cinebook.repository.ScreenRepository;
import com.cinebook.repository.SeatRepository;
import com.cinebook.repository.ShowRepository;
import com.cinebook.repository.TheatreRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TheatreService {

    private final TheatreRepository theatreRepository;
    private final CityRepository cityRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<TheatreDto> getTheatres(Long cityId) {
        List<Theatre> theatres = (cityId != null)
                ? theatreRepository.findByCityIdActiveWithCity(cityId)
                : theatreRepository.findAllActiveWithCity();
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

    @Transactional
    public TheatreDto createTheatre(TheatreRequest request) {
        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + request.getCityId()));

        if (theatreRepository.findByCityIdAndNameIgnoreCase(city.getId(), request.getName().trim()).isPresent()) {
            throw new ConflictException("A theatre with this name already exists in " + city.getName());
        }

        Theatre theatre = Theatre.builder()
                .city(city)
                .name(request.getName().trim())
                .address(request.getAddress().trim())
                .facilities(request.getFacilities().trim())
                .contactInfo(request.getContactInfo().trim())
                .totalScreens(request.getTotalScreens() != null ? request.getTotalScreens() : 2)
                .active(request.getActive() != null ? request.getActive() : true)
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
        theatre.setName(request.getName().trim());
        theatre.setAddress(request.getAddress().trim());
        theatre.setFacilities(request.getFacilities().trim());
        theatre.setContactInfo(request.getContactInfo().trim());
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
        int silverRows = req.getSilverRows() != null ? req.getSilverRows() : Math.max(1, rows / 3);
        int goldRows = req.getGoldRows() != null ? req.getGoldRows() : Math.max(1, rows / 3);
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
            } else {
                category = SeatCategory.PREMIUM;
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
                    "silverRows", req.getSilverRows(),
                    "goldRows", req.getGoldRows(),
                    "premiumRows", req.getPremiumRows(),
                    "aisleAfterColumn", req.getAisleAfterColumn()
            ));
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    public TheatreDto toDto(Theatre t, boolean includeScreens) {
        List<ScreenDto> screens = includeScreens
                ? screenRepository.findByTheatreIdOrderByNameAsc(t.getId()).stream()
                        .map(TheatreService::toScreenDto)
                        .toList()
                : null;
        return TheatreDto.builder()
                .id(t.getId())
                .cityId(t.getCity().getId())
                .cityName(t.getCity().getName())
                .name(t.getName())
                .address(t.getAddress())
                .facilities(t.getFacilities())
                .contactInfo(t.getContactInfo())
                .totalScreens(t.getTotalScreens())
                .active(t.getActive())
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
