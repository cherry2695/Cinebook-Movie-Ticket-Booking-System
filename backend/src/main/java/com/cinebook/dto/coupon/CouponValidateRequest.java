package com.cinebook.dto.coupon;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CouponValidateRequest {

    @NotBlank(message = "Coupon code is required")
    private String code;

    private Long seatLockId;

    private List<FoodOrderSelection> foodItems;

    private BigDecimal orderAmount;

    @Data
    public static class FoodOrderSelection {
        private Long foodItemId;
        private Integer quantity;
    }
}
