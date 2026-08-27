package com.mrpd.server.domain.statistics.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "site_visits",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_device_date",
                    columnNames = {"device_id", "visit_date"})
        })
public class SiteVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Column(name = "ip_address", length = 45) // IP는 필수가 아님 (참고용)
    private String ipAddress;

    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "visited_at", nullable = false)
    private java.time.LocalDateTime visitedAt;

    @Builder
    public SiteVisit(
            String deviceId,
            String ipAddress,
            LocalDate visitDate,
            Long userId,
            java.time.LocalDateTime visitedAt) {
        this.deviceId = deviceId;
        this.ipAddress = ipAddress;
        this.visitDate = visitDate;
        this.userId = userId;
        this.visitedAt = visitedAt;
    }

    public void updateUserId(Long userId) {
        if (this.userId == null && userId != null) {
            this.userId = userId;
        }
    }
}
