package com.mrpd.server.domain.benefitpartner.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name="partner")
@NoArgsConstructor
@SuperBuilder
public class BenefitPartner extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Column(name = "store_tagline")
    private String storeTagline;

    @Column(name = "ceo_name", nullable = false)
    private String ceoName;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private PartnerCategory category;

    private String city;
    private String district;
    private String roadAddress;
    private String detailAddress;

    @Column(name = "contact", nullable = false)
    private String contact;

    private String subwayInfo;
    private String busInfo;
    private String parkingInfo;

    @Column(name = "benefit")
    private String benefit;

    @Column(name = "hours")
    private String hours;

    @Column(name = "photo")
    private String photo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;

    @OneToMany(mappedBy = "benefitPartner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PartnerMenu> menus = new ArrayList<>();
}