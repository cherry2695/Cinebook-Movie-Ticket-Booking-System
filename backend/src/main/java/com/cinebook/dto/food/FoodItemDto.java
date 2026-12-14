package com.cinebook.dto.food;

import com.cinebook.entity.enums.FoodCategory;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class FoodItemDto {
    private Long id;
    private String name;
    private FoodCategory category;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private Boolean available;
    private Boolean isVeg;
}
