package com.cinebook.dto.city;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CityDto {
    private Long id;
    private String name;
    private String state;
    private String regionGroup;
    private Boolean active;
}
