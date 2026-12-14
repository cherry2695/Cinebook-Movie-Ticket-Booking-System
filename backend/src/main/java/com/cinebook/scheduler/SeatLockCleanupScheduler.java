package com.cinebook.scheduler;

import com.cinebook.service.SeatLockService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SeatLockCleanupScheduler {

    private final SeatLockService seatLockService;

    @Scheduled(fixedDelay = 30000)
    public void cleanupExpiredSeatLocks() {
        seatLockService.releaseExpiredLocks();
    }
}
