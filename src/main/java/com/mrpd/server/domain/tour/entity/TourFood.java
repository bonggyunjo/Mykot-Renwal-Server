package com.mrpd.server.domain.tour.entity;

import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@SuperBuilder
public class TourFood extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long ucSeq;
    private String mainTitle;
    private String gunguName;

    @Column(length = 1000)
    private String mainImgNormal;

    private String lng;
    private String lat;

    @Column(columnDefinition = "TEXT")
    private String mainBhf;

    private String rprsMenu;
    private String itemcntnts;
    private String usageDayWeekAndTime;
}
