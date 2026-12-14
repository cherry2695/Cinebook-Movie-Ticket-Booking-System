package com.cinebook.dto.movie;

import com.cinebook.entity.enums.MovieStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MovieRequest {
    @NotBlank(message = "Movie title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Poster URL is required")
    @Size(max = 500)
    private String posterUrl;

    @NotBlank(message = "Banner URL is required")
    @Size(max = 500)
    private String bannerUrl;

    @NotBlank(message = "Genre is required")
    @Size(max = 120)
    private String genre;

    @NotBlank(message = "Language is required")
    @Size(max = 80)
    private String language;

    @NotNull(message = "Duration is required")
    @Min(30)
    @Max(400)
    private Integer durationMinutes;

    @NotNull(message = "Release date is required")
    private LocalDate releaseDate;

    @NotBlank(message = "Certification is required")
    private String certification;

    @NotBlank(message = "Director is required")
    private String director;

    @NotBlank(message = "Cast members are required")
    private String castMembers;

    @NotNull(message = "Rating is required")
    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private BigDecimal rating;

    private String ratingSource;
    private String votesLabel;
    private String formatsSupported = "2D";
    private Long tmdbId;
    private String sourceName;
    private String trailerUrl;

    @NotNull(message = "Status is required")
    private MovieStatus status;
}
