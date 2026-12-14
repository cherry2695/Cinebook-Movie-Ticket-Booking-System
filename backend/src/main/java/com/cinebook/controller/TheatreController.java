package com.cinebook.controller;

import com.cinebook.dto.theatre.ScreenDto;
import com.cinebook.dto.theatre.TheatreDto;
import com.cinebook.dto.theatre.TheatreMoviesResponse;
import com.cinebook.service.TheatreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/theatres")
@RequiredArgsConstructor
@Tag(name = "Theatres", description = "Theatre directory, screens, Google Maps info, and showtime APIs")
public class TheatreController {

    private final TheatreService theatreService;

    @GetMapping
    @Operation(summary = "List active theatres, optionally filtered by cityId or city name")
    public ResponseEntity<List<TheatreDto>> getTheatres(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String city
    ) {
        return ResponseEntity.ok(theatreService.getTheatres(cityId, city));
    }

    @GetMapping("/city/{cityId}")
    @Operation(summary = "List active theatres in a specific city")
    public ResponseEntity<List<TheatreDto>> getTheatresByCity(@PathVariable Long cityId) {
        return ResponseEntity.ok(theatreService.getTheatres(cityId, null));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get theatre details including screens and verification metadata")
    public ResponseEntity<TheatreDto> getTheatre(@PathVariable Long id) {
        return ResponseEntity.ok(theatreService.getTheatreById(id));
    }

    @GetMapping("/{id}/screens")
    @Operation(summary = "List screens configured for a theatre")
    public ResponseEntity<List<ScreenDto>> getTheatreScreens(@PathVariable Long id) {
        return ResponseEntity.ok(theatreService.getTheatreScreens(id));
    }

    @GetMapping("/{id}/movies")
    @Operation(summary = "Get allocated movies and showtimes at a theatre")
    public ResponseEntity<TheatreMoviesResponse> getTheatreMovies(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(theatreService.getTheatreMovies(id, date));
    }
}
