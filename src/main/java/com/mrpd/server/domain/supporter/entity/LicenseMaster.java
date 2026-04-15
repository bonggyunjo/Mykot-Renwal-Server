package com.mrpd.server.domain.supporter.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "license_master")
public class LicenseMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 구분 (LICENSE: 자격증, LANGUAGE: 어학시험) */
    @Column(nullable = false)
    private String type;

    /** 자격증/시험 명칭 (예: 관광통역안내사, TOEIC) */
    @Column(nullable = false, unique = true)
    private String name;

    /** 발급 기관 (예: 한국산업인력공단, ETS) */
    private String issuer;

    /** 카테고리 (관광, 어학, 사무 등 - 필터링용) */
    private String category;

    /** 주요 항목 여부 (추천 리스트 상단 노출용) */
    @Builder.Default
    private boolean isMajor = false;
}