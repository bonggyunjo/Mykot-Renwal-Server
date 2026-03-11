package com.mrpd.server.domain.localroute.entity;

import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "route_like", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"route_id", "user_id"})
})
public class RouteLike extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Builder.Default
    private boolean isActive = true;

    public void toggle() {
        this.isActive = !this.isActive;
    }
}
