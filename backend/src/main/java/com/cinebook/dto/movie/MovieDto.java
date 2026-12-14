package com.cinebook.dto.movie;

import com.cinebook.entity.enums.MovieStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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
    private String ratingSource;
    private String votesLabel;
    private String formatsSupported;
    private Long tmdbId;
    private String sourceName;
    private LocalDateTime lastUpdatedAt;
    private String trailerUrl;
    private MovieStatus status;
    private List<String> languages;
    private List<String> genres;
    private List<CastMemberDto> cast;
    private List<CrewMemberDto> crew;

    @Data
    @Builder
    public static class CastMemberDto {
        private String actorName;
        private String roleName;
        private String avatarUrl;
    }

    @Data
    @Builder
    public static class CrewMemberDto {
        private String memberName;
        private String roleTitle;
        private String avatarUrl;
    }
}
