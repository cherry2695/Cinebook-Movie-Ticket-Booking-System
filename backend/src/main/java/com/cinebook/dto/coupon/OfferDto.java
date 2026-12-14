package com.cinebook.dto.coupon;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OfferDto {
    private Long id;
    private String title;
    private String subtitle;
    private String couponCode;
    private String badgeText;
    private Boolean verified;
    private Boolean active;
    private LocalDateTime validUntil;
}
