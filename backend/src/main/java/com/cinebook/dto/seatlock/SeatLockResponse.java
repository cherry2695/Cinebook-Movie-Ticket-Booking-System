package com.cinebook.dto.seatlock;

import com.cinebook.dto.show.ShowDto;
import com.cinebook.dto.show.ShowSeatDto;
import com.cinebook.entity.enums.SeatLockStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class SeatLockResponse {
    private Long lockId;
    private String lockToken;
    private Long showId;
    private ShowDto show;
    private SeatLockStatus status;
    private LocalDateTime expiresAt;
    private long remainingSeconds;
    private BigDecimal ticketSubtotal;
    private List<ShowSeatDto> seats;
}
