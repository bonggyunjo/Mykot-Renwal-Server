package com.mrpd.server.domain.expert.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 전문가 정보를 나타내는 엔티티 클래스
 * 전문 상담 서비스를 제공하는 전문가의 정보를 저장합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Entity
@Getter
@Setter
@Table(name="expert")
@NoArgsConstructor
@SuperBuilder
public class Expert extends BaseEntity {

    /** 전문가와 연결된 사용자 정보 */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** 이름/상호명 */
    @Column(name = "name", nullable = false)
    private String name;

    /** 이메일 주소 */
    @Column(name = "email", nullable = false)
    private String email;

    /** 전화번호 */
    @Column(name = "phone", nullable = false)
    private String phone;

    /** 웹사이트 주소 */
    @Column(name = "website")
    private String website;

    /** 소재 지역 */
    @Column(name = "city", nullable = false)
    private String city;

    /** 소개/경력 내용 */
    @Column(name = "bio", nullable = false)
    private String bio;

    /** 영업 시간 */
    @Column(name = "hours", nullable = false)
    private String hours;

    /** 시간대 정보 */
    @Column(name = "timezone", nullable = false)
    private String timezone;

    /** 증명 서류 이미지 경로 목록 */
    @ElementCollection
    @CollectionTable(name = "expert_documents", joinColumns = @JoinColumn(name = "expert_id"))
    @Column(name = "document_image_url", length = 500)
    private List<String> documentImages;

    /** 서비스 가능 지역대 */
    @Column(name = "region", nullable = false)
    private String region;

    /** 미팅 방식 (온라인/오프라인 등) */
    @Column(name = "meet", nullable = false)
    private String meet;

    /** 취소/환불/유의사항 정책 */
    @Column(name = "policy", nullable = false)
    private String policy;

    /** 심사/승인 상태 (기본값: PENDING) */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;

    /** 공개 여부 설정 (기본값: PUBLIC) */
    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false)
    @Builder.Default
    private Visibility visibility = Visibility.PUBLIC;

    /** 전문 분야 */
    @Enumerated(EnumType.STRING)
    @Column(name = "specialty", nullable = false)
    private Specialty specialty;
}
