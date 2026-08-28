package com.mrpd.server.domain.joboffer.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.Getter;

/**
 * 구인 정보 생성을 위한 요청 DTO 새로운 구인 정보 등록 시 필요한 모든 정보를 담습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "구인 정보 생성 요청")
@Getter
public class CreateJobOfferRequest {

    /** 회사명 */
    @Translate
    @Schema(description = "회사명", example = "ABC 회사", required = true)
    private String companyName;

    /** 연락처 이메일 */
    @Schema(description = "연락처 이메일", example = "contact@company.com", required = true)
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String contactEmail;

    /** 근무 지역 */
    @Translate
    @Schema(description = "근무 지역", example = "서울", required = true)
    private String region;

    /** 근무 형태 (fulltime, contract, parttime, intern) */
    @Schema(
            description = "근무 형태",
            example = "fulltime",
            allowableValues = {"fulltime", "contract", "parttime", "intern"},
            required = true)
    private String workType;

    /** 구인 제목 */
    @Translate
    @Schema(description = "구인 제목", example = "백엔드 개발자 채용", required = true)
    private String title;

    /** 비자 조건 */
    @Translate
    @Schema(description = "비자 조건", example = "영주권 또는 취업비자 소지자", required = true)
    private String visaConditions;

    /** 언어 수준 요구사항 */
    @Translate
    @Schema(description = "언어 수준 요구사항", example = "영어 중급 이상", required = true)
    private String languageLevel;

    /** 구인 상세 내용 */
    @Translate
    @Schema(
            description = "구인 상세 내용",
            example = "3년 이상의 백엔드 개발 경력을 보유한 개발자를 채용합니다.",
            required = true)
    private String content;

    /** 지원 이메일 */
    @Schema(description = "지원 이메일", example = "apply@company.com")
    private String applyEmailOrLink;
}
