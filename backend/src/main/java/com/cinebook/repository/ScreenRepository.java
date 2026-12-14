package com.cinebook.repository;

import com.cinebook.entity.Screen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScreenRepository extends JpaRepository<Screen, Long> {
    List<Screen> findByTheatreIdOrderByNameAsc(Long theatreId);
    Optional<Screen> findByTheatreIdAndNameIgnoreCase(Long theatreId, String name);
}
