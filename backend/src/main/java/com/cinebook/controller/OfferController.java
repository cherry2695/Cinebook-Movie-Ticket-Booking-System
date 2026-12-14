package com.cinebook.controller;

import com.cinebook.dto.coupon.OfferDto;
import com.cinebook.entity.Offer;
import com.cinebook.repository.OfferRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
@Tag(name = "Offers", description = "Verified offers and promotional placeholders")
public class OfferController {

    private final OfferRepository offerRepository;

    @GetMapping
    @Operation(summary = "List active offers with verified/promotional status")
    public ResponseEntity<List<OfferDto>> getOffers() {
        List<Offer> list = offerRepository.findByActiveTrueOrderByVerifiedDescIdAsc();
        return ResponseEntity.ok(list.stream().map(o -> OfferDto.builder()
                .id(o.getId())
                .title(o.getTitle())
                .subtitle(o.getSubtitle())
                .couponCode(o.getCouponCode())
                .badgeText(o.getBadgeText())
                .verified(o.getVerified())
                .active(o.getActive())
                .validUntil(o.getValidUntil())
                .build()).toList());
    }
}
