package com.cinebook.entity;

import jakarta.persistence.*;
import lombok.*;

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

    @Column(name = "name", nullable = false, length = 180)
    private String name;

    @Column(name = "address", nullable = false, length = 300)
    private String address;

    @Column(name = "facilities", nullable = false, length = 300)
    private String facilities;

    @Column(name = "contact_info", nullable = false, length = 120)
    private String contactInfo;

    @Column(name = "total_screens", nullable = false)
    @Builder.Default
    private Integer totalScreens = 2;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;
}
