package com.cinebook.repository;

import com.cinebook.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findAllByActiveTrueOrderByNameAsc();
    List<City> findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(String name);
    Optional<City> findByNameIgnoreCase(String name);
}
