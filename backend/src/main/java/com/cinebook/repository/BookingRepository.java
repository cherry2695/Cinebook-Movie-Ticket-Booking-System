package com.cinebook.repository;

import com.cinebook.entity.Booking;
import com.cinebook.entity.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
            SELECT DISTINCT b FROM Booking b
            JOIN FETCH b.show s
            JOIN FETCH s.movie
            JOIN FETCH s.theatre t
            JOIN FETCH t.city
            JOIN FETCH s.screen
            JOIN FETCH b.user
            WHERE b.id = :id
            """)
    Optional<Booking> findDetailedById(@Param("id") Long id);

    Optional<Booking> findByBookingReference(String bookingReference);

    Optional<Booking> findByQrToken(String qrToken);

    @Query("""
            SELECT DISTINCT b FROM Booking b
            JOIN FETCH b.show s
            JOIN FETCH s.movie
            JOIN FETCH s.theatre t
            JOIN FETCH t.city
            JOIN FETCH s.screen
            WHERE b.user.id = :userId
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findByUserIdDetailed(@Param("userId") Long userId);

    @Query("""
            SELECT b FROM Booking b
            WHERE b.isDemoSeeded = false
              AND (:status IS NULL OR b.status = :status)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(b.bookingReference) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(b.user.email) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(b.show.movie.title) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY b.createdAt DESC
            """)
    Page<Booking> searchBookings(
            @Param("search") String search,
            @Param("status") BookingStatus status,
            Pageable pageable
    );

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.isDemoSeeded = false AND b.status = :status")
    long countByStatus(@Param("status") BookingStatus status);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.isDemoSeeded = false")
    long countRealBookings();

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.isDemoSeeded = false AND b.status = 'CONFIRMED'")
    BigDecimal sumConfirmedRevenue();

    @Query("""
            SELECT b.show.movie.id, b.show.movie.title, COUNT(b), COALESCE(SUM(b.totalAmount), 0)
            FROM Booking b
            WHERE b.isDemoSeeded = false AND b.status = 'CONFIRMED'
            GROUP BY b.show.movie.id, b.show.movie.title
            ORDER BY COUNT(b) DESC
            """)
    List<Object[]> findPopularMoviesByBookings(Pageable pageable);
}
