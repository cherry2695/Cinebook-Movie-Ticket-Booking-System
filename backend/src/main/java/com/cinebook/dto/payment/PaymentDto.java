package com.cinebook.dto.payment;

import com.cinebook.entity.enums.BookingStatus;
import com.cinebook.entity.enums.PaymentMethod;
import com.cinebook.entity.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentDto {
    private Long id;
    private String paymentReference;
    private Long bookingId;
    private String bookingReference;
    private BookingStatus bookingStatus;
    private PaymentMethod paymentMethod;
    private BigDecimal amount;
    private PaymentStatus status;
    private String transactionId;
    private String failureReason;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
