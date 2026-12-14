package com.cinebook.repository;

import com.cinebook.entity.Show;
import com.cinebook.entity.enums.ShowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.movie
            JOIN FETCH s.theatre t
            JOIN FETCH t.city
            JOIN FETCH s.screen
            WHERE s.movie.id = :movieId
              AND s.status = 'ACTIVE'
              AND s.verified = true
              AND (:cityId IS NULL OR t.city.id = :cityId)
              AND (:showDate IS NULL OR s.showDate = :showDate)
            ORDER BY s.showDate ASC, t.name ASC, s.startTime ASC
            """)
    List<Show> findActiveShowsByMovie(
            @Param("movieId") Long movieId,
            @Param("cityId") Long cityId,
            @Param("showDate") LocalDate showDate
    );

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.movie
            JOIN FETCH s.theatre t
            JOIN FETCH t.city
            JOIN FETCH s.screen
            WHERE s.theatre.id = :theatreId
              AND s.status = 'ACTIVE'
              AND s.verified = true
              AND (:showDate IS NULL OR s.showDate = :showDate)
            ORDER BY s.showDate ASC, s.startTime ASC
            """)
    List<Show> findActiveShowsByTheatre(
            @Param("theatreId") Long theatreId,
            @Param("showDate") LocalDate showDate
    );

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.movie
            JOIN FETCH s.theatre t
            JOIN FETCH t.city
            JOIN FETCH s.screen
            WHERE s.status = 'ACTIVE'
              AND s.verified = true
              AND (:cityId IS NULL OR t.city.id = :cityId)
              AND (:movieId IS NULL OR s.movie.id = :movieId)
              AND (:theatreId IS NULL OR t.id = :theatreId)
              AND (:showDate IS NULL OR s.showDate = :showDate)
            ORDER BY s.showDate ASC, t.name ASC, s.startTime ASC
            """)
    List<Show> findFilteredActiveShows(
            @Param("cityId") Long cityId,
            @Param("movieId") Long movieId,
            @Param("theatreId") Long theatreId,
            @Param("showDate") LocalDate showDate
    );

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.movie
            JOIN FETCH s.theatre t
            JOIN FETCH t.city
            JOIN FETCH s.screen
            ORDER BY s.showDate DESC, s.startTime DESC
            """)
    List<Show> findAllDetailed();

    @Query("""
            SELECT COUNT(s) > 0 FROM Show s
            WHERE s.screen.id = :screenId
              AND s.showDate = :showDate
              AND s.status = :status
              AND (:excludeId IS NULL OR s.id <> :excludeId)
              AND s.startTime < :endTime
              AND s.endTime > :startTime
            """)
    boolean existsOverlappingShow(
            @Param("screenId") Long screenId,
            @Param("showDate") LocalDate showDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("status") ShowStatus status,
            @Param("excludeId") Long excludeId
    );

    boolean existsByMovieIdAndStatus(Long movieId, ShowStatus status);

    boolean existsByTheatreIdAndStatus(Long theatreId, ShowStatus status);

    boolean existsByShowDateGreaterThanEqualAndStatus(LocalDate date, ShowStatus status);

    long countDistinctMovieByTheatreIdAndStatusAndShowDateGreaterThanEqual(
            Long theatreId, ShowStatus status, LocalDate date
    );
}
