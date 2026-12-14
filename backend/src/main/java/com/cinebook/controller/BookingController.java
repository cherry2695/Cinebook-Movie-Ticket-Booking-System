package com.cinebook.controller;

import com.cinebook.dto.booking.BookingDto;
import com.cinebook.dto.booking.CancelBookingRequest;
import com.cinebook.dto.booking.CreateBookingRequest;
import com.cinebook.entity.Booking;
import com.cinebook.service.BookingService;
import com.cinebook.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Booking creation, history, cancellation, QR and PDF ticket APIs")
public class BookingController {

    private final BookingService bookingService;
    private final TicketService ticketService;

    @PostMapping
    @Operation(summary = "Create a pending booking from an active seat lock with optional food & coupon")
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @GetMapping({"/my", "/my-bookings"})
    @Operation(summary = "Get booking history for the authenticated customer")
    public ResponseEntity<List<BookingDto>> getMyBookings() {
        return ResponseEntity.ok(bookingService.getMyBookings());
    }

    @GetMapping("/{bookingId}")
    @Operation(summary = "Get full booking details")
    public ResponseEntity<BookingDto> getBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(bookingService.getBookingById(bookingId));
    }

    @PostMapping("/{bookingId}/cancel")
    @Operation(summary = "Cancel an eligible confirmed booking and release seats")
    public ResponseEntity<BookingDto> cancelBooking(
            @PathVariable Long bookingId,
            @RequestBody(required = false) CancelBookingRequest request
    ) {
        return ResponseEntity.ok(bookingService.cancelBooking(bookingId, request));
    }

    @GetMapping(value = "/{bookingId}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Generate PNG QR code for a booking")
    public ResponseEntity<byte[]> getBookingQr(@PathVariable Long bookingId) {
        Booking booking = bookingService.getAuthorizedBookingEntity(bookingId);
        byte[] qrPng = ticketService.generateQrCodePng(booking, 260);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(qrPng);
    }

    @GetMapping(value = "/{bookingId}/ticket.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Download digital e-ticket as PDF with embedded QR code")
    public ResponseEntity<byte[]> downloadTicketPdf(@PathVariable Long bookingId) {
        BookingService.TicketPdf ticketPdf = bookingService.generateTicketPdf(bookingId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("CineBook-Ticket-" + ticketPdf.bookingReference() + ".pdf")
                        .build()
        );
        return new ResponseEntity<>(ticketPdf.content(), headers, HttpStatus.OK);
    }
}
