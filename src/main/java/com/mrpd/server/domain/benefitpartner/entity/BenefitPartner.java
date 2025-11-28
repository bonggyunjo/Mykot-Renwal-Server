package com.mrpd.server.domain.benefitpartner.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * 혜택 파트너 정보를 나타내는 엔티티 클래스
 * 사용자에게 혜택을 제공하는 파트너 업체의 정보를 저장합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Entity
@Getter
@Setter
@Table(name="partner")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class BenefitPartner extends BaseEntity {

    /** 파트너를 등록한 사용자 정보 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** 상호명 */
    @Column(name = "business_name", length = 255, nullable = false)
    private String businessName;

    /** 대표자 명 */
    @Column(name = "ceo_name", length = 255, nullable = false)
    private String ceoName;

    /** 업체 카테고리 */
    @Column(name = "category", length = 255, nullable = false)
    private String category;

    /** 지역 및 주소 */
    @Column(name = "address", length = 255, nullable = false)
    private String address;

    /** 연락처 */
    @Column(name = "contact", length = 255, nullable = false)
    private String contact;

    /** 제공 혜택 내용 */
    @Column(name = "benefit", length = 255, nullable = false)
    private String benefit;

    /** 영업 시간 */
    @Column(name = "hours", length = 255, nullable = false)
    private String hours;

    /** 가게 사진 경로 */
    @Column(name = "photo", length = 255)
    private String photo;

    /** 승인 상태 (기본값: PENDING) */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;
}
