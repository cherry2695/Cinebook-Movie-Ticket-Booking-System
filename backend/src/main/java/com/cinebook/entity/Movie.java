package com.cinebook.entity;

import com.cinebook.entity.enums.MovieStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movie extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "poster_url", nullable = false, length = 500)
    private String posterUrl;

    @Column(name = "banner_url", nullable = false, length = 500)
    private String bannerUrl;

    @Column(name = "genre", nullable = false, length = 120)
    private String genre;

    @Column(name = "language", nullable = false, length = 80)
    private String language;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "release_date", nullable = false)
    private LocalDate releaseDate;

    @Column(name = "certification", nullable = false, length = 20)
    private String certification;

    @Column(name = "director", nullable = false, length = 150)
    private String director;

    @Column(name = "cast_members", nullable = false, length = 500)
    private String castMembers;

    @Column(name = "rating", nullable = false, precision = 3, scale = 1)
    @Builder.Default
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(name = "rating_source", length = 120)
    private String ratingSource;

    @Column(name = "votes_label", length = 60)
    private String votesLabel;

    @Column(name = "formats_supported", nullable = false, length = 120)
    @Builder.Default
    private String formatsSupported = "2D";

    @Column(name = "tmdb_id")
    private Long tmdbId;

    @Column(name = "source_name", nullable = false, length = 120)
    @Builder.Default
    private String sourceName = "BookMyShow Verified Listing";

    @Column(name = "last_updated_at", nullable = false)
    @Builder.Default
    private LocalDateTime lastUpdatedAt = LocalDateTime.now();

    @Column(name = "trailer_url", length = 500)
    private String trailerUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "ENUM('NOW_SHOWING','COMING_SOON','NO_LONGER_SCREENING')")
    private MovieStatus status;
}
