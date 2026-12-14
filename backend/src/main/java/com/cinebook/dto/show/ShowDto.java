package com.cinebook.dto.show;

import com.cinebook.entity.enums.ShowFormat;
import com.cinebook.entity.enums.ShowStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class ShowDto {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private String moviePosterUrl;
    private Long theatreId;
    private String theatreName;
    private String theatreAddress;
    private Long cityId;
    private String cityName;
    private Long screenId;
    private String screenName;
    private LocalDate showDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String language;
    private ShowFormat format;
    private BigDecimal silverPrice;
    private BigDecimal goldPrice;
    private BigDecimal platinumPrice;
    private BigDecimal reclinerPrice;
    private BigDecimal premiumPrice;
    private BigDecimal startingPrice;
    private Long availableSeats;
    private Long totalSeats;
    private ShowStatus status;
    private Boolean verified;
    private String sourceName;
}
