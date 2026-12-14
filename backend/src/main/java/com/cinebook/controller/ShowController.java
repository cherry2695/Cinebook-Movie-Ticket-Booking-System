package com.cinebook.controller;

import com.cinebook.dto.show.ShowDto;
import com.cinebook.dto.show.ShowSeatLayoutResponse;
import com.cinebook.service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
@Tag(name = "Shows", description = "Showtimes and interactive seat layout APIs")
public class ShowController {

    private final ShowService showService;

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get active shows for a movie filtered by city and/or date")
    public ResponseEntity<List<ShowDto>> getShowsByMovie(
            @PathVariable Long movieId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(showService.getShowsByMovie(movieId, cityId, date));
    }

    @GetMapping("/theatre/{theatreId}")
    @Operation(summary = "Get active shows for a theatre filtered by date")
    public ResponseEntity<List<ShowDto>> getShowsByTheatre(
            @PathVariable Long theatreId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(showService.getShowsByTheatre(theatreId, date));
    }

    @GetMapping("/{showId}")
    @Operation(summary = "Get show details")
    public ResponseEntity<ShowDto> getShow(@PathVariable Long showId) {
        return ResponseEntity.ok(showService.getShowById(showId));
    }

    @GetMapping("/{showId}/seats")
    @Operation(summary = "Get show seating layout and real-time seat availability")
    public ResponseEntity<ShowSeatLayoutResponse> getShowSeats(@PathVariable Long showId) {
        return ResponseEntity.ok(showService.getShowSeats(showId));
    }
}
