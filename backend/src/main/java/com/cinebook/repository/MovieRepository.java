package com.cinebook.repository;

import com.cinebook.entity.Movie;
import com.cinebook.entity.enums.MovieStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByStatusOrderByRatingDesc(MovieStatus status);

    @Query("""
            SELECT DISTINCT m FROM Movie m
            WHERE m.status = 'NOW_SHOWING'
              AND EXISTS (
                  SELECT 1 FROM Show s
                  WHERE s.movie.id = m.id
                    AND s.status = 'ACTIVE'
                    AND s.verified = true
                    AND (:cityId IS NULL OR s.theatre.city.id = :cityId)
                    AND (:cityName IS NULL OR :cityName = '' OR LOWER(s.theatre.city.name) = LOWER(:cityName))
                    AND s.showDate >= :fromDate
              )
            ORDER BY m.rating DESC
            """)
    List<Movie> findNowShowingByCity(
            @Param("cityId") Long cityId,
            @Param("cityName") String cityName,
            @Param("fromDate") LocalDate fromDate
    );

    boolean existsByTitleIgnoreCase(String title);

    @Query("""
            SELECT DISTINCT m FROM Movie m
            WHERE (:status IS NULL OR m.status = :status)
              AND (:genre IS NULL OR :genre = '' OR LOWER(m.genre) LIKE LOWER(CONCAT('%', :genre, '%')))
              AND (:language IS NULL OR :language = '' OR LOWER(m.language) LIKE LOWER(CONCAT('%', :language, '%')))
              AND (:certification IS NULL OR :certification = '' OR UPPER(m.certification) = UPPER(:certification))
              AND (:format IS NULL OR :format = '' OR UPPER(m.formatsSupported) LIKE UPPER(CONCAT('%', :format, '%')))
              AND (:minRating IS NULL OR m.rating >= :minRating)
              AND (:cityId IS NULL OR EXISTS (
                   SELECT 1 FROM Show s
                   WHERE s.movie.id = m.id
                     AND s.status = 'ACTIVE'
                     AND s.theatre.city.id = :cityId
                     AND (:theatreId IS NULL OR s.theatre.id = :theatreId)
                     AND (:showDate IS NULL OR s.showDate = :showDate)
              ))
              AND (:theatreId IS NULL OR EXISTS (
                   SELECT 1 FROM Show s2
                   WHERE s2.movie.id = m.id
                     AND s2.status = 'ACTIVE'
                     AND s2.theatre.id = :theatreId
                     AND (:showDate IS NULL OR s2.showDate = :showDate)
              ))
              AND (:query IS NULL OR :query = ''
                   OR LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(m.genre) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(m.language) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(m.castMembers) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(m.director) LIKE LOWER(CONCAT('%', :query, '%')))
            """)
    Page<Movie> searchAndFilter(
            @Param("query") String query,
            @Param("status") MovieStatus status,
            @Param("genre") String genre,
            @Param("language") String language,
            @Param("certification") String certification,
            @Param("format") String format,
            @Param("minRating") BigDecimal minRating,
            @Param("cityId") Long cityId,
            @Param("theatreId") Long theatreId,
            @Param("showDate") LocalDate showDate,
            Pageable pageable
    );
}
