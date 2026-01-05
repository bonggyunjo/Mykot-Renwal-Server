package com.mrpd.server.domain.benefitpartner.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartnerMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id")
    private BenefitPartner benefitPartner;

    private String menuName;
    private Long price;
    private String menuDescription;
    private String menuPhoto;

    private boolean isHalal;
    private boolean isVegan;
    private int spicyLevel;
}