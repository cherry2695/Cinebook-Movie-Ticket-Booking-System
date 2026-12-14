package com.cinebook.dto.booking;

import com.cinebook.dto.payment.PaymentDto;
import com.cinebook.entity.enums.BookingStatus;
import com.cinebook.entity.enums.SeatCategory;
import com.cinebook.entity.enums.ShowFormat;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class BookingDto {
    private Long id;
    private String bookingReference;
    private String qrToken;
    private String qrCodeBase64;
    private BookingStatus status;

    private Long userId;
    private String userName;
    private String userEmail;

    private Long showId;
    private Long movieId;
    private String movieTitle;
    private String moviePosterUrl;
    private String movieCertification;
    private String movieLanguage;
    private ShowFormat showFormat;
    private Long theatreId;
    private String theatreName;
    private String theatreAddress;
    private String cityName;
    private String screenName;
    private LocalDate showDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private Long seatLockId;
    private LocalDateTime lockExpiresAt;

    private BigDecimal ticketSubtotal;
    private BigDecimal foodSubtotal;
    private BigDecimal convenienceFee;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String couponCode;
    private Boolean isDemoSeeded;
    private String bookingSource;

    private boolean cancellable;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private LocalDateTime createdAt;

    private List<BookedSeatDto> seats;
    private List<BookedFoodDto> foodItems;
    private List<PaymentDto> payments;

    @Data
    @Builder
    public static class BookedSeatDto {
        private Long id;
        private String seatCode;
        private SeatCategory category;
        private BigDecimal price;
    }

    @Data
    @Builder
    public static class BookedFoodDto {
        private Long id;
        private Long foodItemId;
        private String itemName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }
}
