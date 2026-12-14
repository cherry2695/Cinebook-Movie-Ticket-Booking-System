package com.cinebook.dto.theatre;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TheatreRequest {
    @NotNull(message = "City ID is required")
    private Long cityId;

    @NotBlank(message = "Theatre name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Facilities are required")
    private String facilities;

    @NotBlank(message = "Contact info is required")
    private String contactInfo;

    @Min(1)
    private Integer totalScreens = 2;

    private Boolean active = true;
}
