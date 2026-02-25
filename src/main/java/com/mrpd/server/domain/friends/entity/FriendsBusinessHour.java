package com.mrpd.server.domain.friends.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FriendsBusinessHour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id")
    private BenefitPartner benefitPartner;

    @Column(nullable = false)
    private String dayOfWeek;

    private String openTime;
    private String closeTime;

    @Builder.Default
    @Column(name = "is_closed", nullable = false)
    @JsonProperty("isClosed")
    private boolean isClosed = false;
}
