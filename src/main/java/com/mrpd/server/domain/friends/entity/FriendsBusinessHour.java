package com.mrpd.server.domain.friends.entity;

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
    private boolean isClosed = false;
}
