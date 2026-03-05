package com.mrpd.server.domain.tour.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "tour_place")
public class TourPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String contentId;

    private String contentTypeId;

    @Column(nullable = false)
    private String title;

    private String addr1;
    private String addr2;
    private String zipcode;

    private String mapx;
    private String mapy;

    private String firstImage;
    private String firstImage2;

    @Column(columnDefinition = "TEXT")
    private String overview;

    private String tel;

    private LocalDateTime createdAt;

    private String modifiedTime;

    private String eventStartDate;
    private String eventEndDate;

    private String parking;
    private String restDate;

    private String distance;
    private String schedule;
    private String takeTime;
    private String theme;

    private String bookingPlace;
    private String useTimeFestival;

}
