package com.cinebook.service;

import com.cinebook.dto.seatlock.SeatLockRequest;
import com.cinebook.dto.seatlock.SeatLockResponse;
import com.cinebook.dto.show.ShowSeatDto;
import com.cinebook.entity.*;
import com.cinebook.entity.enums.SeatLockStatus;
import com.cinebook.entity.enums.ShowSeatStatus;
import com.cinebook.entity.enums.ShowStatus;
import com.cinebook.exception.BadRequestException;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ForbiddenException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.SeatLockRepository;
import com.cinebook.repository.ShowRepository;
import com.cinebook.repository.ShowSeatRepository;
import com.cinebook.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatLockService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final SeatLockRepository seatLockRepository;
    private final AuthService authService;
    private final ShowService showService;

    @Value("${cinebook.booking.seat-lock-minutes:5}")
    private long seatLockMinutes;

    @Transactional
    public SeatLockResponse createSeatLock(SeatLockRequest request) {
        List<Long> sortedSeatIds = request.getSeatIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();

        if (sortedSeatIds.isEmpty()) {
            throw new BadRequestException("Please select at least one seat.");
        }
        if (sortedSeatIds.size() > 10) {
            throw new BadRequestException("Maximum 10 seats can be selected per booking.");
        }

        User user = authService.getAuthenticatedUserEntity();
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with ID: " + request.getShowId()));

        if (show.getStatus() != ShowStatus.ACTIVE) {
            throw new BadRequestException("This show is no longer active.");
        }

        LocalDateTime now = LocalDateTime.now();

        // Release any previous active lock held by this user for this show so changing selection works cleanly
        List<SeatLock> priorUserLocks = seatLockRepository.findByShowIdAndUserIdAndStatus(
                show.getId(), user.getId(), SeatLockStatus.ACTIVE
        );
        for (SeatLock prior : priorUserLocks) {
            releaseLockEntity(prior, SeatLockStatus.RELEASED);
        }

        // Acquire PESSIMISTIC_WRITE row locks in deterministic order to prevent deadlocks & race conditions
        List<ShowSeat> lockedCandidates = showSeatRepository.findByShowIdAndSeatIdsForUpdate(show.getId(), sortedSeatIds);
        if (lockedCandidates.size() != sortedSeatIds.size()) {
            throw new ResourceNotFoundException("One or more selected seats do not exist for this show.");
        }

        for (ShowSeat ss : lockedCandidates) {
            if (ss.getStatus() == ShowSeatStatus.BOOKED) {
                throw new ConflictException("Seat " + ss.getSeat().getSeatCode() + " is already booked.");
            }
            if (ss.getStatus() == ShowSeatStatus.LOCKED) {
                if (ss.getLockExpiresAt() != null && ss.getLockExpiresAt().isBefore(now)) {
                    // Expired lock: clear stale reference before re-locking
                    if (ss.getSeatLock() != null && ss.getSeatLock().getStatus() == SeatLockStatus.ACTIVE) {
                        ss.getSeatLock().setStatus(SeatLockStatus.EXPIRED);
                        seatLockRepository.save(ss.getSeatLock());
                    }
                    ss.setStatus(ShowSeatStatus.AVAILABLE);
                    ss.setSeatLock(null);
                    ss.setLockedByUser(null);
                    ss.setLockExpiresAt(null);
                } else {
                    throw new ConflictException("Seat " + ss.getSeat().getSeatCode() + " is temporarily locked by another user.");
                }
            }
        }

        LocalDateTime expiresAt = now.plusMinutes(seatLockMinutes);
        SeatLock seatLock = SeatLock.builder()
                .lockToken(UUID.randomUUID().toString())
                .show(show)
                .user(user)
                .expiresAt(expiresAt)
                .status(SeatLockStatus.ACTIVE)
                .build();
        seatLock = seatLockRepository.save(seatLock);

        for (ShowSeat ss : lockedCandidates) {
            ss.setStatus(ShowSeatStatus.LOCKED);
            ss.setSeatLock(seatLock);
            ss.setLockedByUser(user);
            ss.setLockExpiresAt(expiresAt);
        }
        showSeatRepository.saveAll(lockedCandidates);

        return buildResponse(seatLock, lockedCandidates, show);
    }

    @Transactional
    public SeatLockResponse getSeatLock(Long lockId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        SeatLock seatLock = seatLockRepository.findById(lockId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat lock not found."));

        if (!seatLock.getUser().getId().equals(currentUserId)) {
            throw new ForbiddenException("You do not have access to this seat lock.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (seatLock.getStatus() == SeatLockStatus.ACTIVE && seatLock.getExpiresAt().isBefore(now)) {
            releaseLockEntity(seatLock, SeatLockStatus.EXPIRED);
        }

        List<ShowSeat> seats = showSeatRepository.findBySeatLockIdForUpdate(seatLock.getId());
        return buildResponse(seatLock, seats, seatLock.getShow());
    }

    @Transactional
    public void releaseSeatLock(Long lockId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        SeatLock seatLock = seatLockRepository.findById(lockId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat lock not found."));

        if (!seatLock.getUser().getId().equals(currentUserId)) {
            throw new ForbiddenException("You do not have permission to release this seat lock.");
        }

        if (seatLock.getStatus() == SeatLockStatus.ACTIVE) {
            releaseLockEntity(seatLock, SeatLockStatus.RELEASED);
        }
    }

    @Transactional
    public void releaseActiveUserLocksForShow(Long showId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<SeatLock> activeLocks = seatLockRepository.findByShowIdAndUserIdAndStatus(
                showId, currentUserId, SeatLockStatus.ACTIVE
        );
        for (SeatLock lock : activeLocks) {
            releaseLockEntity(lock, SeatLockStatus.RELEASED);
        }
    }

    @Transactional(readOnly = true)
    public SeatLock getLatestActiveUserLockForShow(Long showId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return seatLockRepository.findByShowIdAndUserIdAndStatus(showId, currentUserId, SeatLockStatus.ACTIVE)
                .stream()
                .filter(l -> !l.getExpiresAt().isBefore(LocalDateTime.now()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No active seat lock found for this show."));
    }

    @Transactional
    public int releaseExpiredLocks() {
        LocalDateTime now = LocalDateTime.now();
        List<SeatLock> expiredLocks = seatLockRepository.findByStatusAndExpiresAtBefore(SeatLockStatus.ACTIVE, now);
        for (SeatLock lock : expiredLocks) {
            releaseLockEntity(lock, SeatLockStatus.EXPIRED);
        }

        // Also catch any orphaned locked show seats
        List<ShowSeat> staleSeats = showSeatRepository.findExpiredLockedSeats(now);
        for (ShowSeat ss : staleSeats) {
            ss.setStatus(ShowSeatStatus.AVAILABLE);
            ss.setSeatLock(null);
            ss.setLockedByUser(null);
            ss.setLockExpiresAt(null);
        }
        if (!staleSeats.isEmpty()) {
            showSeatRepository.saveAll(staleSeats);
        }

        if (!expiredLocks.isEmpty() || !staleSeats.isEmpty()) {
            log.info("Released {} expired seat locks and {} stale show seats.", expiredLocks.size(), staleSeats.size());
        }
        return expiredLocks.size();
    }

    public void releaseLockEntity(SeatLock seatLock, SeatLockStatus targetStatus) {
        List<ShowSeat> seats = showSeatRepository.findBySeatLockIdForUpdate(seatLock.getId());
        for (ShowSeat ss : seats) {
            if (ss.getStatus() == ShowSeatStatus.LOCKED) {
                ss.setStatus(ShowSeatStatus.AVAILABLE);
                ss.setSeatLock(null);
                ss.setLockedByUser(null);
                ss.setLockExpiresAt(null);
            }
        }
        showSeatRepository.saveAll(seats);
        seatLock.setStatus(targetStatus);
        seatLockRepository.save(seatLock);
    }

    private SeatLockResponse buildResponse(SeatLock lock, List<ShowSeat> showSeats, Show show) {
        long remainingSeconds = lock.getStatus() == SeatLockStatus.ACTIVE
                ? Math.max(0, Duration.between(LocalDateTime.now(), lock.getExpiresAt()).getSeconds())
                : 0;

        BigDecimal subtotal = showSeats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ShowSeatDto> seatDtos = showSeats.stream()
                .sorted(Comparator.comparing((ShowSeat ss) -> ss.getSeat().getRowIndex())
                        .thenComparing(ss -> ss.getSeat().getColIndex()))
                .map(ss -> ShowSeatDto.builder()
                        .showSeatId(ss.getId())
                        .seatId(ss.getSeat().getId())
                        .rowLabel(ss.getSeat().getRowLabel())
                        .seatNumber(ss.getSeat().getSeatNumber())
                        .seatCode(ss.getSeat().getSeatCode())
                        .category(ss.getSeat().getCategory())
                        .rowIndex(ss.getSeat().getRowIndex())
                        .colIndex(ss.getSeat().getColIndex())
                        .aisleAfter(ss.getSeat().getAisleAfter())
                        .status(ss.getStatus())
                        .price(ss.getPrice())
                        .lockedByCurrentUser(true)
                        .lockExpiresAt(ss.getLockExpiresAt())
                        .build())
                .toList();

        long available = showSeatRepository.countByShowIdAndStatus(show.getId(), ShowSeatStatus.AVAILABLE);

        return SeatLockResponse.builder()
                .lockId(lock.getId())
                .lockToken(lock.getLockToken())
                .showId(show.getId())
                .show(showService.toDto(show, available, (long) show.getScreen().getSeatCapacity()))
                .status(lock.getStatus())
                .expiresAt(lock.getExpiresAt())
                .remainingSeconds(remainingSeconds)
                .ticketSubtotal(subtotal)
                .seats(seatDtos)
                .build();
    }
}
