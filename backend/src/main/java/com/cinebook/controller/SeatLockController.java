package com.cinebook.controller;

import com.cinebook.dto.seatlock.SeatLockRequest;
import com.cinebook.dto.seatlock.SeatLockResponse;
import com.cinebook.service.SeatLockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/seat-locks")
@RequiredArgsConstructor
@Tag(name = "Seat Locks", description = "Transactional 5-minute seat locking and release APIs")
public class SeatLockController {

    private final SeatLockService seatLockService;

    @PostMapping
    @Operation(summary = "Lock selected seats (up to 10) for 5 minutes")
    public ResponseEntity<SeatLockResponse> createLock(@Valid @RequestBody SeatLockRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(seatLockService.createSeatLock(request));
    }

    @GetMapping("/{lockId}")
    @Operation(summary = "Get active seat lock details and remaining countdown")
    public ResponseEntity<SeatLockResponse> getLock(@PathVariable Long lockId) {
        return ResponseEntity.ok(seatLockService.getSeatLock(lockId));
    }

    @DeleteMapping("/{lockId}")
    @Operation(summary = "Release a seat lock")
    public ResponseEntity<Map<String, String>> releaseLock(@PathVariable Long lockId) {
        seatLockService.releaseSeatLock(lockId);
        return ResponseEntity.ok(Map.of("message", "Seat lock released."));
    }
}
