package com.cinebook.repository;

import com.cinebook.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfferRepository extends JpaRepository<Offer, Long> {
    List<Offer> findByActiveTrueOrderByVerifiedDescIdAsc();
}
