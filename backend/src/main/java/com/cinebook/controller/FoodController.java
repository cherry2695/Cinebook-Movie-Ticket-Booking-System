package com.cinebook.controller;

import com.cinebook.dto.food.FoodItemDto;
import com.cinebook.entity.enums.FoodCategory;
import com.cinebook.service.FoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food-items")
@RequiredArgsConstructor
@Tag(name = "Food & Beverages", description = "Cinema food and beverage catalog APIs")
public class FoodController {

    private final FoodService foodService;

    @GetMapping
    @Operation(summary = "List available food and beverage items, optionally filtered by category")
    public ResponseEntity<List<FoodItemDto>> getFoodItems(@RequestParam(required = false) FoodCategory category) {
        return ResponseEntity.ok(foodService.getAvailableFoodItems(category));
    }
}
