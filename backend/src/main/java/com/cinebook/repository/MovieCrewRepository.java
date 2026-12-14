package com.cinebook.repository;

import com.cinebook.entity.MovieCrew;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieCrewRepository extends JpaRepository<MovieCrew, Long> {
    List<MovieCrew> findByMovieIdOrderBySortOrderAsc(Long movieId);
}
