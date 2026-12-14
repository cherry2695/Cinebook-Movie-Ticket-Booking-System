package com.cinebook.service;

import com.cinebook.dto.coupon.CouponDto;
import com.cinebook.dto.coupon.CouponValidateRequest;
import com.cinebook.dto.coupon.CouponValidationResponse;
import com.cinebook.entity.Coupon;
import com.cinebook.entity.FoodItem;
import com.cinebook.entity.ShowSeat;
import com.cinebook.entity.enums.DiscountType;
import com.cinebook.exception.BadRequestException;
import com.cinebook.repository.CouponRepository;
import com.cinebook.repository.FoodItemRepository;
import com.cinebook.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final ShowSeatRepository showSeatRepository;
    private final FoodItemRepository foodItemRepository;

    @Transactional(readOnly = true)
    public List<CouponDto> getActiveCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return couponRepository.findByActiveTrueOrderByCodeAsc().stream()
                .filter(c -> !now.isBefore(c.getValidFrom()) && !now.isAfter(c.getValidUntil()))
                .filter(c -> c.getUsedCount() < c.getUsageLimit())
                .map(c -> CouponDto.builder()
                        .id(c.getId())
                        .code(c.getCode())
                        .description(c.getDescription())
                        .discountType(c.getDiscountType())
                        .discountValue(c.getDiscountValue())
                        .minOrderAmount(c.getMinOrderAmount())
                        .maxDiscountAmount(c.getMaxDiscountAmount())
                        .validUntil(c.getValidUntil())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(CouponValidateRequest request) {
        BigDecimal orderSubtotal = resolveServerOrderAmount(request);
        try {
            Coupon coupon = validateCouponEntity(request.getCode(), orderSubtotal);
            BigDecimal discount = computeDiscount(coupon, orderSubtotal);
            return CouponValidationResponse.builder()
                    .valid(true)
                    .code(coupon.getCode())
                    .description(coupon.getDescription())
                    .discountAmount(discount)
                    .message("Coupon " + coupon.getCode() + " applied! You save Rs. " + discount)
                    .build();
        } catch (BadRequestException ex) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .code(request.getCode().trim().toUpperCase())
                    .discountAmount(BigDecimal.ZERO)
                    .message(ex.getMessage())
                    .build();
        }
    }

    public Coupon validateCouponEntity(String rawCode, BigDecimal orderSubtotal) {
        if (rawCode == null || rawCode.isBlank()) {
            throw new BadRequestException("Coupon code is required.");
        }
        String code = rawCode.trim().toUpperCase();
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new BadRequestException("Invalid coupon code: " + code));

        LocalDateTime now = LocalDateTime.now();
        if (!Boolean.TRUE.equals(coupon.getActive())) {
            throw new BadRequestException("This coupon is no longer active.");
        }
        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
            throw new BadRequestException("This coupon has expired.");
        }
        if (coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("This coupon has reached its usage limit.");
        }
        if (orderSubtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order amount of Rs. " + coupon.getMinOrderAmount() + " required for " + coupon.getCode());
        }
        return coupon;
    }

    public BigDecimal computeDiscount(Coupon coupon, BigDecimal orderSubtotal) {
        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = orderSubtotal
                    .multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                discount = coupon.getMaxDiscountAmount();
            }
        } else {
            discount = coupon.getDiscountValue();
        }
        if (discount.compareTo(orderSubtotal) > 0) {
            discount = orderSubtotal;
        }
        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveServerOrderAmount(CouponValidateRequest request) {
        if (request.getSeatLockId() != null) {
            List<ShowSeat> lockedSeats = showSeatRepository.findBySeatLockIdForUpdate(request.getSeatLockId());
            BigDecimal ticketSubtotal = lockedSeats.stream()
                    .map(ShowSeat::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal foodSubtotal = BigDecimal.ZERO;
            if (request.getFoodItems() != null) {
                for (CouponValidateRequest.FoodOrderSelection sel : request.getFoodItems()) {
                    if (sel.getFoodItemId() != null && sel.getQuantity() != null && sel.getQuantity() > 0) {
                        FoodItem item = foodItemRepository.findById(sel.getFoodItemId()).orElse(null);
                        if (item != null && Boolean.TRUE.equals(item.getAvailable())) {
                            foodSubtotal = foodSubtotal.add(
                                    item.getPrice().multiply(BigDecimal.valueOf(sel.getQuantity()))
                            );
                        }
                    }
                }
            }
            return ticketSubtotal.add(foodSubtotal);
        }
        return request.getOrderAmount() != null ? request.getOrderAmount() : BigDecimal.ZERO;
    }
}
