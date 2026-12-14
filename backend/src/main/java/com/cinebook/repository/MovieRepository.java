package com.cinebook.repository;

import com.cinebook.entity.Movie;
import com.cinebook.entity.enums.MovieStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByStatusOrderByRatingDesc(MovieStatus status);

    boolean existsByTitleIgnoreCase(String title);

    @Query("""
            SELECT m FROM Movie m
            WHERE (:status IS NULL OR m.status = :status)
              AND (:genre IS NULL OR :genre = '' OR LOWER(m.genre) LIKE LOWER(CONCAT('%', :genre, '%')))
              AND (:language IS NULL OR :language = '' OR LOWER(m.language) LIKE LOWER(CONCAT('%', :language, '%')))
              AND (:certification IS NULL OR :certification = '' OR UPPER(m.certification) = UPPER(:certification))
              AND (:query IS NULL OR :query = ''
                   OR LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(m.genre) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(m.language) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(m.castMembers) LIKE LOWER(CONCAT('%', :query, '%')))
            """)
    Page<Movie> searchAndFilter(
            @Param("query") String query,
            @Param("status") MovieStatus status,
            @Param("genre") String genre,
            @Param("language") String language,
            @Param("certification") String certification,
            Pageable pageable
    );
}
