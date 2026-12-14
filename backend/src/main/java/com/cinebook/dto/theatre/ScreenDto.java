package com.cinebook.dto.theatre;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScreenDto {
    private Long id;
    private Long theatreId;
    private String theatreName;
    private String name;
    private Integer seatCapacity;
    private String layoutConfig;
}
