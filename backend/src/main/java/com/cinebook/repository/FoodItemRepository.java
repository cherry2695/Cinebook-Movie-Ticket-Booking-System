package com.cinebook.repository;

import com.cinebook.entity.FoodItem;
import com.cinebook.entity.enums.FoodCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    List<FoodItem> findByAvailableTrueOrderByCategoryAscNameAsc();
    List<FoodItem> findByAvailableTrueAndCategoryOrderByNameAsc(FoodCategory category);
}
