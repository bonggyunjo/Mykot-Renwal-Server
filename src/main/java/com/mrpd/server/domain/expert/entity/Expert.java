package com.mrpd.server.domain.expert.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@Table(name="export")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Expert extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // 이름/상호명
    @Column(name = "name", nullable = false)
    private String name;

    // 이메일
    @Column(name = "email", nullable = false)
    private String email;

    // 전화번호
    @Column(name = "phone", nullable = false)
    private String phone;

    // 웹사이트
    @Column(name = "website")
    private Long website;

    // 지역
    @Column(name = "city", nullable = false)
    private String city;

    // 소개/경력
    @Column(name = "bio", nullable = false)
    private String bio;

    // 영업 시간
    @Column(name = "hours", nullable = false)
    private String hours;

    // 시간대
    @Column(name = "timezone", nullable = false)
    private String timezone;

    // 가능 지역대
    @Column(name = "region", nullable = false)
    private String region;

    // 미팅 방식
    @Column(name = "meet", nullable = false)
    private String meet;

    // 취소/환불/유의사항
    @Column(name = "policy", nullable = false)
    private String policy;

    // 심사/승인 상태
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;

    // 공개 여부
    @Enumerated(EnumType.STRING)
    @Column(name = "visibility")
    private Visibility visibility;

    // 전문 분야
    @Enumerated(EnumType.STRING)
    @Column(name = "specialty", nullable = false)
    private Specialty specialty;

}
