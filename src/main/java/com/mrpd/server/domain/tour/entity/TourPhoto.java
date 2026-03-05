package com.mrpd.server.domain.tour.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tour_photo")
public class TourPhoto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String externalId;

    private String title;
    private String imageUrl;
    private String location;
    private String eventMonth;

    @Column(length = 1000)
    private String searchKeywords;

    private String photographer;
    private String createdAt;
}
