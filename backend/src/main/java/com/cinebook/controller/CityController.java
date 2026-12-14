package com.cinebook.controller;

import com.cinebook.dto.city.CityDto;
import com.cinebook.service.CityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cities")
@RequiredArgsConstructor
@Tag(name = "Cities", description = "City discovery and search APIs")
public class CityController {

    private final CityService cityService;

    @GetMapping
    @Operation(summary = "List active cities with optional search filter")
    public ResponseEntity<List<CityDto>> getCities(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(cityService.getCities(search));
    }

    @GetMapping("/{cityId}")
    @Operation(summary = "Get city details by ID")
    public ResponseEntity<CityDto> getCityById(@PathVariable Long cityId) {
        return ResponseEntity.ok(cityService.getCityById(cityId));
    }
}
