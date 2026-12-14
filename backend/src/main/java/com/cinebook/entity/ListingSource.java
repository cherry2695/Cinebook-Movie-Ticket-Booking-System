package com.cinebook.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "listing_sources")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ListingSource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_name", nullable = false, length = 120)
    private String sourceName;

    @Column(name = "entity_type", nullable = false, length = 60)
    private String entityType;

    @Column(name = "notes", length = 400)
    private String notes;

    @Column(name = "last_synced_at", nullable = false)
    private LocalDateTime lastSyncedAt;

    @Column(name = "status", nullable = false, length = 40)
    private String status;
}
