package com.cinebook.dto.show;

import com.cinebook.entity.enums.ShowFormat;
import com.cinebook.entity.enums.ShowStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ShowRequest {
    @NotNull(message = "Movie ID is required")
    private Long movieId;

    @NotNull(message = "Theatre ID is required")
    private Long theatreId;

    @NotNull(message = "Screen ID is required")
    private Long screenId;

    @NotNull(message = "Show date is required")
    private LocalDate showDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    private LocalTime endTime;

    @NotBlank(message = "Language is required")
    private String language;

    @NotNull(message = "Format is required")
    private ShowFormat format;

    @NotNull(message = "Silver price is required")
    @DecimalMin("50.00")
    private BigDecimal silverPrice;

    @NotNull(message = "Gold price is required")
    @DecimalMin("50.00")
    private BigDecimal goldPrice;

    @DecimalMin("50.00")
    private BigDecimal platinumPrice;

    @DecimalMin("50.00")
    private BigDecimal reclinerPrice;

    @NotNull(message = "Premium price is required")
    @DecimalMin("50.00")
    private BigDecimal premiumPrice;

    private ShowStatus status = ShowStatus.ACTIVE;
}
