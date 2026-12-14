package com.cinebook.dto.theatre;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TheatreDto {
    private Long id;
    private Long cityId;
    private String cityName;
    private String name;
    private String address;
    private String facilities;
    private String contactInfo;
    private Integer totalScreens;
    private Boolean active;
    private List<ScreenDto> screens;
}
