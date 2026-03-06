package com.mrpd.server.domain.tour.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "tour_info_office")
public class TourInfoOffice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String uioSeq;

    private String name;

    @Column(length = 500)
    private String address;

    private String tel;
    private String opTime;
    private String lat;
    private String lng;
    private String foreignLang;

    @Column(columnDefinition = "TEXT")
    private String introduction;
}
