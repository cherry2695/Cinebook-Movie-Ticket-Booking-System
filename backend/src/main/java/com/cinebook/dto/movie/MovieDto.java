package com.cinebook.dto.movie;

import com.cinebook.entity.enums.MovieStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class MovieDto {
    private Long id;
    private String title;
    private String description;
    private String posterUrl;
    private String bannerUrl;
    private String genre;
    private String language;
    private Integer durationMinutes;
    private LocalDate releaseDate;
    private String certification;
    private String director;
    private String castMembers;
    private BigDecimal rating;
    private String trailerUrl;
    private MovieStatus status;
}
