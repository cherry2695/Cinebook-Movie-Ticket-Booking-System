package com.cinebook.dto.coupon;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CouponValidationResponse {
    private boolean valid;
    private String code;
    private String description;
    private BigDecimal discountAmount;
    private String message;
}
