package com.cinebook.dto.seatlock;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class SeatLockRequest {

    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotEmpty(message = "Please select at least one seat")
    @Size(max = 10, message = "Maximum 10 seats can be selected per booking")
    private List<Long> seatIds;
}
