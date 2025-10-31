package com.mrpd.server.domain.joboffer.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 구인 정보 조회 시 응답으로 반환하는 DTO
 * 구인 정보의 전체 필드를 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
@Builder
public class AllJobOfferResponse {

    /** 구인 정보 ID */
    private Long id;

    /** 회사명 */
    private String companyName;

    /** 연락처 이메일 */
    private String contactEmail;

    /** 근무 지역 */
    private String region;

    /** 근무 형태 (표시 이름) */
    private String workType;

    /** 구인 제목 */
    private String title;

    /** 비자 조건 */
    private String visaConditions;

    /** 언어 수준 요구사항 */
    private String languageLevel;

    /** 구인 상세 내용 */
    private String content;

    /** 지원 이메일 */
    private String applyEmail;

    /** 지원 링크 */
    private String applyLink;

    /** 생성 일시 */
    private LocalDateTime createdAt;

    /** 조회수 */
    private Integer viewCount;
}
