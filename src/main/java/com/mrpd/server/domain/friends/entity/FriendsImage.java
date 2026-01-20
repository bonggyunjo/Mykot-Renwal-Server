package com.mrpd.server.domain.friends.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "friends_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FriendsImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String imagePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friends_id")
    private BenefitPartner benefitPartner;
}
