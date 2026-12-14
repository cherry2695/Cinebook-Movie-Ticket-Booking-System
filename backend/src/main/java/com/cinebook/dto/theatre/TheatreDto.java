package com.cinebook.dto.theatre;

import com.cinebook.entity.enums.TheatreType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TheatreDto {
    private Long id;
    private Long cityId;
    private String cityName;
    private String state;
    private String name;
    private String address;
    private String locality;
    private TheatreType theatreType;
    private String facilities;
    private String contactInfo;
    private Double latitude;
    private Double longitude;
    private String googleMapsUrl;
    private String imageUrl;
    private String sourceName;
    private LocalDateTime lastVerifiedAt;
    private Integer totalScreens;
    private Boolean active;
    private String operationalStatus;
    private Long availableMoviesCount;
    private List<ScreenDto> screens;
}
