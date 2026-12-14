package com.cinebook.controller;

import com.cinebook.dto.theatre.TheatreDto;
import com.cinebook.service.TheatreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
@RequiredArgsConstructor
@Tag(name = "Theatres", description = "Theatre discovery by city and theatre details APIs")
public class TheatreController {

    private final TheatreService theatreService;

    @GetMapping
    @Operation(summary = "List active theatres, optionally filtered by cityId")
    public ResponseEntity<List<TheatreDto>> getTheatres(@RequestParam(required = false) Long cityId) {
        return ResponseEntity.ok(theatreService.getTheatres(cityId));
    }

    @GetMapping("/city/{cityId}")
    @Operation(summary = "List active theatres in a specific city")
    public ResponseEntity<List<TheatreDto>> getTheatresByCity(@PathVariable Long cityId) {
        return ResponseEntity.ok(theatreService.getTheatres(cityId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get theatre details including screens")
    public ResponseEntity<TheatreDto> getTheatre(@PathVariable Long id) {
        return ResponseEntity.ok(theatreService.getTheatreById(id));
    }
}
