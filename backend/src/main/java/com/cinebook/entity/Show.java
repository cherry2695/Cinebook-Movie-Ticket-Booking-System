package com.cinebook.entity;

import com.cinebook.entity.enums.ShowFormat;
import com.cinebook.entity.enums.ShowStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "shows")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Show extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theatre_id", nullable = false)
    private Theatre theatre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Column(name = "show_date", nullable = false)
    private LocalDate showDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "language", nullable = false, length = 60)
    private String language;

    @Column(name = "format", nullable = false, length = 16)
    private ShowFormat format;

    @Column(name = "silver_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal silverPrice;

    @Column(name = "gold_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal goldPrice;

    @Column(name = "platinum_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal platinumPrice;

    @Column(name = "recliner_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal reclinerPrice;

    @Column(name = "premium_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal premiumPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "ENUM('ACTIVE','CANCELLED')")
    @Builder.Default
    private ShowStatus status = ShowStatus.ACTIVE;

    @Column(name = "verified", nullable = false)
    @Builder.Default
    private Boolean verified = true;

    @Column(name = "source_name", nullable = false, length = 120)
    @Builder.Default
    private String sourceName = "Verified Cinema Schedule";
}
