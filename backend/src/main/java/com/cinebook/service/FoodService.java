package com.cinebook.service;

import com.cinebook.dto.food.FoodItemDto;
import com.cinebook.entity.FoodItem;
import com.cinebook.entity.enums.FoodCategory;
import com.cinebook.repository.FoodItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodService {

    private final FoodItemRepository foodItemRepository;

    @Transactional(readOnly = true)
    public List<FoodItemDto> getAvailableFoodItems(FoodCategory category) {
        List<FoodItem> items = (category != null)
                ? foodItemRepository.findByAvailableTrueAndCategoryOrderByNameAsc(category)
                : foodItemRepository.findByAvailableTrueOrderByCategoryAscNameAsc();
        return items.stream().map(FoodService::toDto).toList();
    }

    public static FoodItemDto toDto(FoodItem item) {
        return FoodItemDto.builder()
                .id(item.getId())
                .name(item.getName())
                .category(item.getCategory())
                .description(item.getDescription())
                .imageUrl(item.getImageUrl())
                .price(item.getPrice())
                .available(item.getAvailable())
                .isVeg(item.getIsVeg())
                .build();
    }
}
