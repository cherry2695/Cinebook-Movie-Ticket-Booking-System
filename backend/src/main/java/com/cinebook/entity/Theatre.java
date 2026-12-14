package com.cinebook.entity;

import com.cinebook.entity.enums.TheatreType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "theatres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Theatre extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @Column(name = "state", nullable = false, length = 100)
    private String state;

    @Column(name = "name", nullable = false, length = 180)
    private String name;

    @Column(name = "address", nullable = false, length = 300)
    private String address;

    @Column(name = "locality", nullable = false, length = 120)
    @Builder.Default
    private String locality = "Central";

    @Enumerated(EnumType.STRING)
    @Column(name = "theatre_type", nullable = false, columnDefinition = "ENUM('MULTIPLEX','SINGLE_SCREEN')")
    @Builder.Default
    private TheatreType theatreType = TheatreType.MULTIPLEX;

    @Column(name = "facilities", nullable = false, length = 300)
    private String facilities;

    @Column(name = "contact_info", nullable = false, length = 120)
    private String contactInfo;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "google_maps_url", length = 500)
    private String googleMapsUrl;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "source_name", nullable = false, length = 120)
    @Builder.Default
    private String sourceName = "Google Maps / BookMyShow";

    @Column(name = "last_verified_at", nullable = false)
    @Builder.Default
    private LocalDateTime lastVerifiedAt = LocalDateTime.now();

    @Column(name = "total_screens", nullable = false)
    @Builder.Default
    private Integer totalScreens = 2;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(name = "operational_status", nullable = false, length = 40)
    @Builder.Default
    private String operationalStatus = "OPERATIONAL";
}
