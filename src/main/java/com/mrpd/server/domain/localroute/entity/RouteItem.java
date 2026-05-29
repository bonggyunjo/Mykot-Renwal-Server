package com.mrpd.server.domain.localroute.entity;

import com.mrpd.server.domain.localroute.dto.request.CreateRouteRequest;
import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.List;
import lombok.*;
import org.hibernate.annotations.BatchSize;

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
        BICYCLE,
        BUS,
        SUBWAY,
        TAXI
    }

    private String transportMemo;

    @Column(columnDefinition = "TEXT")
    private String content;

    @BatchSize(size = 100)
    @OneToMany(mappedBy = "routeItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RouteItemImage> images;

    private String tip;

    private String linkUrl;

    private String spendingTime;
    private Integer expense;
    private String durationToNext;
    private Integer transportExpense;

    public void update(CreateRouteRequest.ItemRequest itemReq) {
        this.placeName = itemReq.getPlaceName();
        this.zipNo = itemReq.getZipNo();
        this.roadAddr = itemReq.getRoadAddr();
        this.detailAddr = itemReq.getDetailAddr();
        this.latitude = itemReq.getLatitude();
        this.longitude = itemReq.getLongitude();
        this.sequence = itemReq.getSequence();
        this.visitTime =
                itemReq.getVisitTime() != null ? LocalTime.parse(itemReq.getVisitTime()) : null;
        this.transportMethod = itemReq.getTransportMethod();
        this.transportMemo = itemReq.getTransportMemo();
        this.content = itemReq.getContent();
        this.tip = itemReq.getTip();
        this.linkUrl = itemReq.getLinkUrl();
        this.spendingTime = itemReq.getSpendingTime();
        this.expense = itemReq.getExpense();
        this.durationToNext = itemReq.getDurationToNext();
        this.transportExpense = itemReq.getTransportExpense();
    }

}
