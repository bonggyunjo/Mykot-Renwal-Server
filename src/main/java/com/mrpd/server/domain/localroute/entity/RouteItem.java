package com.mrpd.server.domain.localroute.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.List;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "route_item")
public class RouteItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id")
    private Route route;

    private String placeName;
    private String zipNo;
    private String roadAddr;
    private String detailAddr;
    private Double latitude;
    private Double longitude;

    private Integer sequence;
    private LocalTime visitTime;

    @Enumerated(EnumType.STRING)
    private TransportMethod transportMethod;

    @Getter
    @RequiredArgsConstructor
    public enum TransportMethod {
        WALK,
        CAR,
        PUBLIC_TRANSPORTATION,
        BICYCLE
    }

    private String transportMemo;

    @Column(columnDefinition = "TEXT")
    private String content;

    @OneToMany(mappedBy = "routeItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RouteItemImage> images;

    private String tip;

    private String linkUrl;
}
