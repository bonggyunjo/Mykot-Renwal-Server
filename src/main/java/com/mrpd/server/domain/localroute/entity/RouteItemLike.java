package com.mrpd.server.domain.localroute.entity;

import com.mrpd.server.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "route_item_like",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"route_item_id", "user_id"})})
public class RouteItemLike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_item_id", nullable = false)
    private RouteItem routeItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @Builder.Default private boolean isActive = true;

    public void toggle() {
        this.isActive = !this.isActive;
    }

    @jakarta.persistence.Column(name = "created_at", updatable = false)
    @lombok.Builder.Default
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();
}
