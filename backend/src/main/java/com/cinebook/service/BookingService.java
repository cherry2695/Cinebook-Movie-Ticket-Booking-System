package com.cinebook.service;

import com.cinebook.dto.booking.BookingDto;
import com.cinebook.dto.booking.CancelBookingRequest;
import com.cinebook.dto.booking.CreateBookingRequest;
import com.cinebook.dto.common.PageResponse;
import com.cinebook.dto.payment.PaymentDto;
import com.cinebook.entity.*;
import com.cinebook.entity.enums.*;
import com.cinebook.exception.BadRequestException;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ForbiddenException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.*;
import com.cinebook.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String REF_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final BookingRepository bookingRepository;
    private final SeatLockRepository seatLockRepository;
    private final ShowSeatRepository showSeatRepository;
    private final FoodItemRepository foodItemRepository;
    private final PaymentRepository paymentRepository;
    private final AuthService authService;
    private final CouponService couponService;
    private final SeatLockService seatLockService;
    private final TicketService ticketService;

    @Value("${cinebook.booking.convenience-fee-per-ticket:30.00}")
    private BigDecimal convenienceFeePerTicket;

    @Value("${cinebook.booking.gst-rate:0.18}")
    private BigDecimal gstRate;

    @Value("${cinebook.booking.cancellation-cutoff-hours:2}")
    private long cancellationCutoffHours;

    @Transactional
    public BookingDto createBooking(CreateBookingRequest request) {
        User user = authService.getAuthenticatedUserEntity();
        SeatLock seatLock = seatLockRepository.findById(request.getSeatLockId())
                .orElseThrow(() -> new ResourceNotFoundException("Seat lock not found."));

        if (!seatLock.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("You do not own this seat lock.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (seatLock.getStatus() != SeatLockStatus.ACTIVE || seatLock.getExpiresAt().isBefore(now)) {
            if (seatLock.getStatus() == SeatLockStatus.ACTIVE) {
                seatLockService.releaseLockEntity(seatLock, SeatLockStatus.EXPIRED);
            }
            throw new ConflictException("Your seat lock has expired. Please select seats again.");
        }

        List<ShowSeat> lockedShowSeats = showSeatRepository.findBySeatLockIdForUpdate(seatLock.getId());
        if (lockedShowSeats.isEmpty()) {
            throw new BadRequestException("No seats are associated with this lock.");
        }

        for (ShowSeat ss : lockedShowSeats) {
            if (ss.getStatus() != ShowSeatStatus.LOCKED
                    || ss.getLockedByUser() == null
                    || !ss.getLockedByUser().getId().equals(user.getId())) {
                throw new ConflictException("One or more seats in your lock are no longer available.");
            }
        }

        BigDecimal ticketSubtotal = lockedShowSeats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<BookingFoodItem> bookingFoodItems = new ArrayList<>();
        BigDecimal foodSubtotal = BigDecimal.ZERO;

        if (request.getFoodItems() != null) {
            for (CreateBookingRequest.FoodSelection sel : request.getFoodItems()) {
                FoodItem item = foodItemRepository.findById(sel.getFoodItemId())
                        .orElseThrow(() -> new ResourceNotFoundException("Food item not found: " + sel.getFoodItemId()));
                if (!Boolean.TRUE.equals(item.getAvailable())) {
                    throw new BadRequestException(item.getName() + " is currently unavailable.");
                }
                BigDecimal lineTotal = item.getPrice()
                        .multiply(BigDecimal.valueOf(sel.getQuantity()))
                        .setScale(2, RoundingMode.HALF_UP);
                foodSubtotal = foodSubtotal.add(lineTotal);
                bookingFoodItems.add(BookingFoodItem.builder()
                        .foodItem(item)
                        .itemName(item.getName())
                        .quantity(sel.getQuantity())
                        .unitPrice(item.getPrice())
                        .totalPrice(lineTotal)
                        .build());
            }
        }

        BigDecimal convenienceFee = convenienceFeePerTicket
                .multiply(BigDecimal.valueOf(lockedShowSeats.size()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxAmount = convenienceFee
                .multiply(gstRate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal discountAmount = BigDecimal.ZERO;
        String appliedCoupon = null;
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            BigDecimal eligibleSubtotal = ticketSubtotal.add(foodSubtotal);
            Coupon coupon = couponService.validateCouponEntity(request.getCouponCode(), eligibleSubtotal);
            discountAmount = couponService.computeDiscount(coupon, eligibleSubtotal);
            appliedCoupon = coupon.getCode();
        }

        BigDecimal totalAmount = ticketSubtotal
                .add(foodSubtotal)
                .add(convenienceFee)
                .add(taxAmount)
                .subtract(discountAmount);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }
        totalAmount = totalAmount.setScale(2, RoundingMode.HALF_UP);

        Booking booking = Booking.builder()
                .bookingReference(generateBookingReference())
                .user(user)
                .show(seatLock.getShow())
                .seatLock(seatLock)
                .ticketSubtotal(ticketSubtotal)
                .foodSubtotal(foodSubtotal)
                .convenienceFee(convenienceFee)
                .taxAmount(taxAmount)
                .discountAmount(discountAmount)
                .totalAmount(totalAmount)
                .couponCode(appliedCoupon)
                .isDemoSeeded(false)
                .bookingSource("CINEBOOK_WEB")
                .status(BookingStatus.PENDING)
                .qrToken(UUID.randomUUID().toString())
                .build();

        for (ShowSeat ss : lockedShowSeats) {
            BookingSeat bs = BookingSeat.builder()
                    .booking(booking)
                    .showSeat(ss)
                    .seatCode(ss.getSeat().getSeatCode())
                    .category(ss.getSeat().getCategory())
                    .price(ss.getPrice())
                    .activeSeatKey(null)
                    .build();
            booking.getSeats().add(bs);
        }

        for (BookingFoodItem bfi : bookingFoodItems) {
            bfi.setBooking(booking);
            booking.getFoodItems().add(bfi);
        }

        booking = bookingRepository.save(booking);
        return toDto(booking, false);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getMyBookings() {
        Long userId = SecurityUtils.getCurrentUserId();
        return bookingRepository.findByUserIdDetailed(userId).stream()
                .map(b -> toDto(b, b.getStatus() == BookingStatus.CONFIRMED))
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingDto getBookingById(Long bookingId) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        CineBookUserDetailsOrThrow(booking);
        return toDto(booking, booking.getStatus() == BookingStatus.CONFIRMED);
    }

    @Transactional(readOnly = true)
    public Booking getAuthorizedBookingEntity(Long bookingId) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        CineBookUserDetailsOrThrow(booking);
        return booking;
    }

    @Transactional(readOnly = true)
    public TicketPdf generateTicketPdf(Long bookingId) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        CineBookUserDetailsOrThrow(booking);
        return new TicketPdf(booking.getBookingReference(), ticketService.generateTicketPdf(booking));
    }

    public record TicketPdf(String bookingReference, byte[] content) {
    }

    @Transactional(readOnly = true)
    public BookingDto verifyTicketByQrToken(String qrToken) {
        Booking booking = bookingRepository.findByQrToken(qrToken)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or unknown ticket QR token."));
        // Non-PII ticket summary
        return BookingDto.builder()
                .id(booking.getId())
                .bookingReference(booking.getBookingReference())
                .qrToken(booking.getQrToken())
                .status(booking.getStatus())
                .movieTitle(booking.getShow().getMovie().getTitle())
                .movieCertification(booking.getShow().getMovie().getCertification())
                .movieLanguage(booking.getShow().getLanguage())
                .showFormat(booking.getShow().getFormat())
                .theatreName(booking.getShow().getTheatre().getName())
                .cityName(booking.getShow().getTheatre().getCity().getName())
                .screenName(booking.getShow().getScreen().getName())
                .showDate(booking.getShow().getShowDate())
                .startTime(booking.getShow().getStartTime())
                .seats(booking.getSeats().stream()
                        .map(s -> BookingDto.BookedSeatDto.builder()
                                .id(s.getId())
                                .seatCode(s.getSeatCode())
                                .category(s.getCategory())
                                .price(s.getPrice())
                                .build())
                        .toList())
                .build();
    }

    @Transactional
    public BookingDto cancelBooking(Long bookingId, CancelBookingRequest request) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        CineBookUserDetailsOrThrow(booking);

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed bookings can be cancelled.");
        }

        LocalDateTime showStart = LocalDateTime.of(booking.getShow().getShowDate(), booking.getShow().getStartTime());
        if (LocalDateTime.now().plusHours(cancellationCutoffHours).isAfter(showStart)) {
            throw new BadRequestException("Bookings cannot be cancelled within " + cancellationCutoffHours + " hours of showtime.");
        }

        List<Long> showSeatIds = booking.getSeats().stream()
                .map(bs -> bs.getShowSeat().getId())
                .sorted()
                .toList();
        List<ShowSeat> showSeats = showSeatRepository.findAllByIdInForUpdate(showSeatIds);
        for (ShowSeat ss : showSeats) {
            ss.setStatus(ShowSeatStatus.AVAILABLE);
            ss.setSeatLock(null);
            ss.setLockedByUser(null);
            ss.setLockExpiresAt(null);
        }
        showSeatRepository.saveAll(showSeats);

        for (BookingSeat bs : booking.getSeats()) {
            bs.setActiveSeatKey(null);
        }

        List<Payment> payments = paymentRepository.findByBookingIdOrderByCreatedAtDesc(booking.getId());
        for (Payment p : payments) {
            if (p.getStatus() == PaymentStatus.SUCCESS) {
                p.setStatus(PaymentStatus.REFUNDED);
                paymentRepository.save(p);
            }
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancellationReason(
                request != null && request.getReason() != null && !request.getReason().isBlank()
                        ? request.getReason().trim()
                        : "Cancelled by customer"
        );
        booking = bookingRepository.save(booking);
        return toDto(booking, false);
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingDto> getAllBookingsForAdmin(String search, BookingStatus status, int page, int size) {
        Page<BookingDto> result = bookingRepository
                .searchBookings(search, status, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100)))
                .map(b -> toDto(b, false));
        return PageResponse.from(result);
    }

    private void CineBookUserDetailsOrThrow(Booking booking) {
        var current = SecurityUtils.getCurrentUser();
        boolean isAdmin = current.getRole() == UserRole.ADMIN;
        if (!isAdmin && !booking.getUser().getId().equals(current.getId())) {
            throw new ForbiddenException("You do not have permission to access this booking.");
        }
    }

    public boolean isCancellable(Booking booking) {
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        LocalDateTime showStart = LocalDateTime.of(booking.getShow().getShowDate(), booking.getShow().getStartTime());
        return !LocalDateTime.now().plusHours(cancellationCutoffHours).isAfter(showStart);
    }

    private String generateBookingReference() {
        StringBuilder sb = new StringBuilder("CB-");
        for (int i = 0; i < 8; i++) {
            sb.append(REF_CHARS.charAt(RANDOM.nextInt(REF_CHARS.length())));
        }
        return sb.toString();
    }

    public BookingDto toDto(Booking b, boolean includeQrBase64) {
        List<PaymentDto> paymentDtos = paymentRepository.findByBookingIdOrderByCreatedAtDesc(b.getId()).stream()
                .map(p -> PaymentDto.builder()
                        .id(p.getId())
                        .paymentReference(p.getPaymentReference())
                        .bookingId(b.getId())
                        .bookingReference(b.getBookingReference())
                        .bookingStatus(b.getStatus())
                        .paymentMethod(p.getPaymentMethod())
                        .amount(p.getAmount())
                        .status(p.getStatus())
                        .transactionId(p.getTransactionId())
                        .failureReason(p.getFailureReason())
                        .paidAt(p.getPaidAt())
                        .createdAt(p.getCreatedAt())
                        .build())
                .toList();

        Show show = b.getShow();
        return BookingDto.builder()
                .id(b.getId())
                .bookingReference(b.getBookingReference())
                .qrToken(b.getQrToken())
                .qrCodeBase64(includeQrBase64 ? ticketService.generateQrCodeBase64(b) : null)
                .status(b.getStatus())
                .userId(b.getUser().getId())
                .userName(b.getUser().getFullName())
                .userEmail(b.getUser().getEmail())
                .showId(show.getId())
                .movieId(show.getMovie().getId())
                .movieTitle(show.getMovie().getTitle())
                .moviePosterUrl(show.getMovie().getPosterUrl())
                .movieCertification(show.getMovie().getCertification())
                .movieLanguage(show.getLanguage())
                .showFormat(show.getFormat())
                .theatreId(show.getTheatre().getId())
                .theatreName(show.getTheatre().getName())
                .theatreAddress(show.getTheatre().getAddress())
                .cityName(show.getTheatre().getCity().getName())
                .screenName(show.getScreen().getName())
                .showDate(show.getShowDate())
                .startTime(show.getStartTime())
                .endTime(show.getEndTime())
                .seatLockId(b.getSeatLock() != null ? b.getSeatLock().getId() : null)
                .lockExpiresAt(b.getSeatLock() != null ? b.getSeatLock().getExpiresAt() : null)
                .ticketSubtotal(b.getTicketSubtotal())
                .foodSubtotal(b.getFoodSubtotal())
                .convenienceFee(b.getConvenienceFee())
                .taxAmount(b.getTaxAmount())
                .discountAmount(b.getDiscountAmount())
                .totalAmount(b.getTotalAmount())
                .couponCode(b.getCouponCode())
                .isDemoSeeded(b.getIsDemoSeeded())
                .bookingSource(b.getBookingSource())
                .cancellable(isCancellable(b))
                .cancelledAt(b.getCancelledAt())
                .cancellationReason(b.getCancellationReason())
                .createdAt(b.getCreatedAt())
                .seats(b.getSeats().stream()
                        .map(s -> BookingDto.BookedSeatDto.builder()
                                .id(s.getId())
                                .seatCode(s.getSeatCode())
                                .category(s.getCategory())
                                .price(s.getPrice())
                                .build())
                        .toList())
                .foodItems(b.getFoodItems().stream()
                        .map(f -> BookingDto.BookedFoodDto.builder()
                                .id(f.getId())
                                .foodItemId(f.getFoodItem().getId())
                                .itemName(f.getItemName())
                                .quantity(f.getQuantity())
                                .unitPrice(f.getUnitPrice())
                                .totalPrice(f.getTotalPrice())
                                .build())
                        .toList())
                .payments(paymentDtos)
                .build();
    }
}
