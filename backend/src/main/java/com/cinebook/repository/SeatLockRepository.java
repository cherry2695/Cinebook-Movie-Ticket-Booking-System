package com.cinebook.repository;

import com.cinebook.entity.SeatLock;
import com.cinebook.entity.enums.SeatLockStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SeatLockRepository extends JpaRepository<SeatLock, Long> {
    Optional<SeatLock> findByLockToken(String lockToken);
    List<SeatLock> findByStatusAndExpiresAtBefore(SeatLockStatus status, LocalDateTime now);
    List<SeatLock> findByShowIdAndUserIdAndStatus(Long showId, Long userId, SeatLockStatus status);
}
