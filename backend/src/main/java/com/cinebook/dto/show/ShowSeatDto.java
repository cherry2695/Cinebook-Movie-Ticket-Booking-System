package com.cinebook.dto.show;

import com.cinebook.entity.enums.SeatCategory;
import com.cinebook.entity.enums.ShowSeatStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ShowSeatDto {
    private Long showSeatId;
    private Long seatId;
    private String rowLabel;
    private Integer seatNumber;
    private String seatCode;
    private SeatCategory category;
    private Integer rowIndex;
    private Integer colIndex;
    private Boolean aisleAfter;
    private ShowSeatStatus status;
    private BigDecimal price;
    private Boolean lockedByCurrentUser;
    private LocalDateTime lockExpiresAt;
}
