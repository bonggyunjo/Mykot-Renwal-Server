package com.mrpd.server.domain.friends.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoogleReviews {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String author;
    private int rating;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String wroteAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friends_id")
    private BenefitPartner benefitPartner;
}
