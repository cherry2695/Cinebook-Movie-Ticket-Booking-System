package com.cinebook.dto.theatre;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScreenRequest {
    @NotBlank(message = "Screen name is required")
    private String name;

    @NotNull(message = "Rows count is required")
    @Min(3)
    @Max(15)
    private Integer rowsCount = 8;

    @NotNull(message = "Seats per row is required")
    @Min(4)
    @Max(24)
    private Integer seatsPerRow = 12;

    @Min(0)
    @Max(10)
    private Integer silverRows = 2;

    @Min(0)
    @Max(10)
    private Integer goldRows = 3;

    @Min(0)
    @Max(10)
    private Integer platinumRows = 2;

    @Min(0)
    @Max(10)
    private Integer reclinerRows = 1;

    @Min(0)
    @Max(10)
    private Integer premiumRows = 0;

    @Min(0)
    @Max(20)
    private Integer aisleAfterColumn = 6;
}
