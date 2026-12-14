package com.cinebook.repository;

import com.cinebook.entity.ShowSeat;
import com.cinebook.entity.enums.ShowSeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    @Query("""
            SELECT ss FROM ShowSeat ss
            JOIN FETCH ss.seat s
            WHERE ss.show.id = :showId
            ORDER BY s.rowIndex ASC, s.colIndex ASC
            """)
    List<ShowSeat> findByShowIdOrdered(@Param("showId") Long showId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT ss FROM ShowSeat ss
            JOIN FETCH ss.seat s
            WHERE ss.show.id = :showId
              AND ss.seat.id IN :seatIds
            ORDER BY ss.id ASC
            """)
    List<ShowSeat> findByShowIdAndSeatIdsForUpdate(
            @Param("showId") Long showId,
            @Param("seatIds") List<Long> seatIds
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT ss FROM ShowSeat ss
            JOIN FETCH ss.seat s
            WHERE ss.seatLock.id = :seatLockId
            ORDER BY ss.id ASC
            """)
    List<ShowSeat> findBySeatLockIdForUpdate(@Param("seatLockId") Long seatLockId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT ss FROM ShowSeat ss
            WHERE ss.id IN :showSeatIds
            ORDER BY ss.id ASC
            """)
    List<ShowSeat> findAllByIdInForUpdate(@Param("showSeatIds") List<Long> showSeatIds);

    @Query("""
            SELECT ss FROM ShowSeat ss
            WHERE ss.status = 'LOCKED'
              AND ss.lockExpiresAt IS NOT NULL
              AND ss.lockExpiresAt < :now
            """)
    List<ShowSeat> findExpiredLockedSeats(@Param("now") LocalDateTime now);

    long countByShowIdAndStatus(Long showId, ShowSeatStatus status);

    @Query("""
            SELECT ss.show.id, COUNT(ss)
            FROM ShowSeat ss
            WHERE ss.show.id IN :showIds AND ss.status = :status
            GROUP BY ss.show.id
            """)
    List<Object[]> countByShowIdsAndStatus(
            @Param("showIds") List<Long> showIds,
            @Param("status") ShowSeatStatus status
    );
}
