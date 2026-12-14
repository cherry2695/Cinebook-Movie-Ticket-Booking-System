package com.cinebook.controller;

import com.cinebook.dto.booking.BookingDto;
import com.cinebook.dto.booking.CreateBookingRequest;
import com.cinebook.dto.payment.ProcessPaymentRequest;
import com.cinebook.dto.seatlock.SeatLockRequest;
import com.cinebook.dto.seatlock.SeatLockResponse;
import com.cinebook.dto.show.ShowDto;
import com.cinebook.dto.show.ShowSeatLayoutResponse;
import com.cinebook.entity.enums.PaymentMethod;
import com.cinebook.service.BookingService;
import com.cinebook.service.PaymentService;
import com.cinebook.service.SeatLockService;
import com.cinebook.service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
@Tag(name = "Shows", description = "Showtimes, interactive seat layout, and show-scoped seat lock/confirm APIs")
public class ShowController {

    private final ShowService showService;
    private final SeatLockService seatLockService;
    private final BookingService bookingService;
    private final PaymentService paymentService;

    @GetMapping
    @Operation(summary = "Get active verified shows filtered by cityId, movieId, theatreId, and/or date")
    public ResponseEntity<List<ShowDto>> getShows(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long theatreId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(showService.getFilteredShows(cityId, movieId, theatreId, date));
    }

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get active shows for a movie filtered by city and/or date")
    public ResponseEntity<List<ShowDto>> getShowsByMovie(
            @PathVariable Long movieId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(showService.getShowsByMovie(movieId, cityId, date));
    }

    @GetMapping("/theatre/{theatreId}")
    @Operation(summary = "Get active shows for a theatre filtered by date")
    public ResponseEntity<List<ShowDto>> getShowsByTheatre(
            @PathVariable Long theatreId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(showService.getShowsByTheatre(theatreId, date));
    }

    @GetMapping("/{showId}")
    @Operation(summary = "Get show details")
    public ResponseEntity<ShowDto> getShow(@PathVariable Long showId) {
        return ResponseEntity.ok(showService.getShowById(showId));
    }

    @GetMapping("/{showId}/seats")
    @Operation(summary = "Get show seating layout and real-time seat availability")
    public ResponseEntity<ShowSeatLayoutResponse> getShowSeats(@PathVariable Long showId) {
        return ResponseEntity.ok(showService.getShowSeats(showId));
    }

    @PostMapping("/{showId}/seats/lock")
    @Operation(summary = "Temporarily lock selected seats for this show (5 minutes)")
    public ResponseEntity<SeatLockResponse> lockShowSeats(
            @PathVariable Long showId,
            @RequestBody ShowSeatIdsPayload payload
    ) {
        SeatLockRequest req = new SeatLockRequest();
        req.setShowId(showId);
        req.setSeatIds(payload.getSeatIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(seatLockService.createSeatLock(req));
    }

    @DeleteMapping("/{showId}/seats/lock")
    @Operation(summary = "Release the authenticated user's active seat lock for this show")
    public ResponseEntity<Map<String, String>> unlockShowSeats(@PathVariable Long showId) {
        seatLockService.releaseActiveUserLocksForShow(showId);
        return ResponseEntity.ok(Map.of("message", "Show seat lock released."));
    }

    @PostMapping("/{showId}/seats/confirm")
    @Operation(summary = "Atomically create and confirm booking for locked seats of this show")
    public ResponseEntity<BookingDto> confirmShowSeats(
            @PathVariable Long showId,
            @RequestBody(required = false) ConfirmShowSeatsPayload payload
    ) {
        Long lockId = (payload != null && payload.getLockId() != null)
                ? payload.getLockId()
                : seatLockService.getLatestActiveUserLockForShow(showId).getId();

        CreateBookingRequest bookingReq = new CreateBookingRequest();
        bookingReq.setSeatLockId(lockId);
        if (payload != null) {
            bookingReq.setFoodItems(payload.getFoodItems());
            bookingReq.setCouponCode(payload.getCouponCode());
        }
        BookingDto created = bookingService.createBooking(bookingReq);

        ProcessPaymentRequest payReq = new ProcessPaymentRequest();
        payReq.setBookingId(created.getId());
        payReq.setPaymentMethod(payload != null && payload.getPaymentMethod() != null ? payload.getPaymentMethod() : PaymentMethod.UPI);
        payReq.setSimulateFailure(false);
        paymentService.processPayment(payReq);

        return ResponseEntity.ok(bookingService.getBookingById(created.getId()));
    }

    @Data
    public static class ShowSeatIdsPayload {
        private List<Long> seatIds;
    }

    @Data
    public static class ConfirmShowSeatsPayload {
        private Long lockId;
        private List<CreateBookingRequest.FoodSelection> foodItems;
        private String couponCode;
        private PaymentMethod paymentMethod;
    }
}
