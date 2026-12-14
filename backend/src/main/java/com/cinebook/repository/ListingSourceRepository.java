package com.cinebook.repository;

import com.cinebook.entity.ListingSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingSourceRepository extends JpaRepository<ListingSource, Long> {
    List<ListingSource> findAllByOrderByLastSyncedAtDesc();
}
