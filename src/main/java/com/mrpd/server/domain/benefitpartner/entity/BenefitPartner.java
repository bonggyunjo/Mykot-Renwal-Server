package com.mrpd.server.domain.benefitpartner.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@Table(name="partner")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class BenefitPartner extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // 상호명
    @Column(name = "business_name", length = 255, nullable = false)
    private String businessName;

    // 대표자 명
    @Column(name = "ceo_name", length = 255, nullable = false)
    private String ceoName;

    // 카테고리
    @Column(name = "category", length = 255, nullable = false)
    private String category;

    // 지역 및 주소
    @Column(name = "address", length = 255, nullable = false)
    private String address;

    // 연락처
    @Column(name = "contact", length = 255, nullable = false)
    private String contact;

    // 혜택 내용
    @Column(name = "benefit", length = 255, nullable = false)
    private String benefit;

    // 영업 시간
    @Column(name = "hours", length = 255, nullable = false)
    private String hours;

    // 가게 사진
    @Column(name = "photo", length = 255)
    private String photo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.PENDING;

}
