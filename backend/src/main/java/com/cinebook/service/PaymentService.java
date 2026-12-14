package com.cinebook.service;

import com.cinebook.dto.payment.PaymentDto;
import com.cinebook.dto.payment.ProcessPaymentRequest;
import com.cinebook.entity.*;
import com.cinebook.entity.enums.*;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ForbiddenException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.*;
import com.cinebook.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final ShowSeatRepository showSeatRepository;
    private final SeatLockRepository seatLockRepository;
    private final CouponRepository couponRepository;
    private final SeatLockService seatLockService;

    @Transactional
    public PaymentDto processPayment(ProcessPaymentRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Booking booking = bookingRepository.findDetailedById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + request.getBookingId()));

        if (!booking.getUser().getId().equals(currentUserId)) {
            throw new ForbiddenException("You cannot pay for another user's booking.");
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new ConflictException("Duplicate payment prevented: this booking is already confirmed.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.EXPIRED) {
            throw new ConflictException("This booking is " + booking.getStatus().name().toLowerCase() + " and cannot be paid.");
        }

        LocalDateTime now = LocalDateTime.now();
        SeatLock seatLock = booking.getSeatLock();
        if (seatLock == null || seatLock.getStatus() != SeatLockStatus.ACTIVE || seatLock.getExpiresAt().isBefore(now)) {
            if (seatLock != null && seatLock.getStatus() == SeatLockStatus.ACTIVE) {
                seatLockService.releaseLockEntity(seatLock, SeatLockStatus.EXPIRED);
            }
            booking.setStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);
            throw new ConflictException("Your 5-minute seat lock has expired. Please select seats again.");
        }

        // Simulated payment failure: record FAILED payment, keep booking PENDING & seat lock alive for retry
        if (request.isSimulateFailure()) {
            Payment failedPayment = Payment.builder()
                    .paymentReference("PAY-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase())
                    .booking(booking)
                    .user(booking.getUser())
                    .paymentMethod(request.getPaymentMethod())
                    .amount(booking.getTotalAmount())
                    .status(PaymentStatus.FAILED)
                    .failureReason("Simulated payment gateway decline (" + request.getPaymentMethod().name() + "). You can retry while your seat lock is active.")
                    .build();
            failedPayment = paymentRepository.save(failedPayment);
            return toDto(failedPayment);
        }

        // Acquire pessimistic write locks on all show seats before confirming
        List<Long> showSeatIds = booking.getSeats().stream()
                .map(bs -> bs.getShowSeat().getId())
                .sorted()
                .toList();
        List<ShowSeat> showSeats = showSeatRepository.findAllByIdInForUpdate(showSeatIds);

        for (ShowSeat ss : showSeats) {
            if (ss.getStatus() == ShowSeatStatus.BOOKED) {
                throw new ConflictException("Seat " + ss.getSeat().getSeatCode() + " has already been booked.");
            }
            if (ss.getStatus() != ShowSeatStatus.LOCKED
                    || ss.getLockedByUser() == null
                    || !ss.getLockedByUser().getId().equals(currentUserId)) {
                throw new ConflictException("Seat lock is no longer valid for seat " + ss.getSeat().getSeatCode());
            }
        }

        for (ShowSeat ss : showSeats) {
            ss.setStatus(ShowSeatStatus.BOOKED);
            ss.setSeatLock(null);
            ss.setLockedByUser(null);
            ss.setLockExpiresAt(null);
        }
        showSeatRepository.saveAll(showSeats);

        seatLock.setStatus(SeatLockStatus.CONFIRMED);
        seatLockRepository.save(seatLock);

        for (BookingSeat bs : booking.getSeats()) {
            bs.setActiveSeatKey("SHOW_" + booking.getShow().getId() + "_SEAT_" + bs.getShowSeat().getSeat().getId());
        }

        if (booking.getCouponCode() != null) {
            couponRepository.findByCodeIgnoreCase(booking.getCouponCode()).ifPresent(coupon -> {
                coupon.setUsedCount(coupon.getUsedCount() + 1);
                couponRepository.save(coupon);
            });
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        Payment successPayment = Payment.builder()
                .paymentReference("PAY-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase())
                .booking(booking)
                .user(booking.getUser())
                .paymentMethod(request.getPaymentMethod())
                .amount(booking.getTotalAmount())
                .status(PaymentStatus.SUCCESS)
                .transactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                .paidAt(now)
                .build();
        successPayment = paymentRepository.save(successPayment);

        return toDto(successPayment);
    }

    @Transactional(readOnly = true)
    public PaymentDto getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));
        var current = SecurityUtils.getCurrentUser();
        if (current.getRole() != UserRole.ADMIN && !payment.getUser().getId().equals(current.getId())) {
            throw new ForbiddenException("You do not have access to this payment.");
        }
        return toDto(payment);
    }

    private PaymentDto toDto(Payment p) {
        return PaymentDto.builder()
                .id(p.getId())
                .paymentReference(p.getPaymentReference())
                .bookingId(p.getBooking().getId())
                .bookingReference(p.getBooking().getBookingReference())
                .bookingStatus(p.getBooking().getStatus())
                .paymentMethod(p.getPaymentMethod())
                .amount(p.getAmount())
                .status(p.getStatus())
                .transactionId(p.getTransactionId())
                .failureReason(p.getFailureReason())
                .paidAt(p.getPaidAt())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
