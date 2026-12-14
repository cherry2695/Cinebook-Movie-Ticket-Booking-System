package com.cinebook.repository;

import com.cinebook.entity.MovieCast;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieCastRepository extends JpaRepository<MovieCast, Long> {
    List<MovieCast> findByMovieIdOrderBySortOrderAsc(Long movieId);
}
