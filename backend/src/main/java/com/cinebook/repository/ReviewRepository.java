package com.cinebook.repository;

import com.cinebook.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByUserIdAndMovieId(Long userId, Long movieId);

    @Query("""
            SELECT r FROM Review r
            JOIN FETCH r.user
            WHERE r.movie.id = :movieId
            ORDER BY r.createdAt DESC
            """)
    List<Review> findByMovieIdWithUser(@Param("movieId") Long movieId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.movie.id = :movieId")
    Double findAverageRatingByMovieId(@Param("movieId") Long movieId);
}
