package com.mrpd.server.domain.localroute.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "route_item_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteItemImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String imagePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_item_id")
    private RouteItem routeItem;
}
