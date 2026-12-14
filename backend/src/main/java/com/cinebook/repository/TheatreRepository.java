package com.cinebook.repository;

import com.cinebook.entity.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {
    @Query("SELECT t FROM Theatre t JOIN FETCH t.city WHERE t.active = true ORDER BY t.city.name ASC, t.theatreType ASC, t.name ASC")
    List<Theatre> findAllActiveWithCity();

    @Query("SELECT t FROM Theatre t JOIN FETCH t.city WHERE t.city.id = :cityId AND t.active = true ORDER BY t.theatreType ASC, t.name ASC")
    List<Theatre> findByCityIdActiveWithCity(@Param("cityId") Long cityId);

    @Query("SELECT t FROM Theatre t JOIN FETCH t.city WHERE LOWER(t.city.name) = LOWER(:cityName) AND t.active = true ORDER BY t.theatreType ASC, t.name ASC")
    List<Theatre> findByCityNameActiveWithCity(@Param("cityName") String cityName);

    @Query("SELECT t FROM Theatre t JOIN FETCH t.city ORDER BY t.id DESC")
    List<Theatre> findAllWithCity();

    Optional<Theatre> findByCityIdAndNameIgnoreCase(Long cityId, String name);
}
