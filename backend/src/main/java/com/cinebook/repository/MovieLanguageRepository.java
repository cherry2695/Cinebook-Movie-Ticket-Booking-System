package com.cinebook.repository;

import com.cinebook.entity.MovieLanguage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieLanguageRepository extends JpaRepository<MovieLanguage, Long> {
    List<MovieLanguage> findByMovieId(Long movieId);
}
