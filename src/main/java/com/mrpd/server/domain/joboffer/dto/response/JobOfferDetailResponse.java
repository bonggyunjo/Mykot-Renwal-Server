package com.mrpd.server.domain.joboffer.dto.response;

import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * 구인 정보 조회 시 응답으로 반환하는 DTO 단일 조회 및 목록 조회에서 구인 정보의 전체 필드를 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Translate
@Schema(description = "구인 정보 상세 응답")
@Getter
@Builder
public class JobOfferDetailResponse {

    /** 구인 정보 ID */
    @Schema(description = "구인 정보 ID", example = "1")
    private Long id;

    /** 회사명 */
    @Translate
    @Schema(description = "회사명", example = "ABC 회사")
    private String companyName;

    /** 연락처 이메일 */
    @Schema(description = "연락처 이메일", example = "contact@company.com")
    private String contactEmail;

    /** 근무 지역 */
    @Translate
    @Schema(description = "근무 지역", example = "서울")
    private String region;

    /** 근무 형태 (표시 이름) */
    @Translate
    @Schema(description = "근무 형태", example = "정규직")
    private String workType;

    /** 구인 제목 */
    @Translate
    @Schema(description = "구인 제목", example = "백엔드 개발자 채용")
    private String title;

    /** 비자 조건 */
    @Translate
    @Schema(description = "비자 조건", example = "영주권 또는 취업비자 소지자")
    private String visaConditions;

    /** 언어 수준 요구사항 */
    @Translate
    @Schema(description = "언어 수준 요구사항", example = "영어 중급 이상")
    private String languageLevel;

    /** 구인 상세 내용 */
    @Translate
    @Schema(description = "구인 상세 내용", example = "3년 이상의 백엔드 개발 경력을 보유한 개발자를 채용합니다.")
    private String content;

    /** 지원 이메일 */
    @Schema(description = "지원 이메일", example = "apply@company.com")
    private String applyEmailOrLink;

    /** 생성 일시 */
    @Schema(description = "생성 일시", example = "2024-01-01T00:00:00")
    private Instant createdAt;

    /** 조회수 */
    @Schema(description = "조회수", example = "10")
    private Integer viewCount;

    /** 승인 상태 */
    @Schema(description = "승인 상태", example = "PENDING")
    private Status status;
}
