package com.cinebook.controller;

import com.cinebook.dto.booking.BookingDto;
import com.cinebook.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Public non-PII ticket QR verification endpoint")
public class TicketController {

    private final BookingService bookingService;

    @GetMapping("/verify/{qrToken}")
    @Operation(summary = "Verify a digital ticket using its opaque QR token")
    public ResponseEntity<BookingDto> verifyTicket(@PathVariable String qrToken) {
        return ResponseEntity.ok(bookingService.verifyTicketByQrToken(qrToken));
    }
}
