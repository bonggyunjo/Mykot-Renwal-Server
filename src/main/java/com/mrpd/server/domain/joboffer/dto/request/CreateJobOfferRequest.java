package com.mrpd.server.domain.joboffer.dto.request;

import lombok.Getter;

/**
 * 구인 정보 생성을 위한 요청 DTO
 * 새로운 구인 정보 등록 시 필요한 모든 정보를 담습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
public class CreateJobOfferRequest {

    /** 회사명 */
    private String companyName;

    /** 연락처 이메일 */
    private String contactEmail;

    /** 근무 지역 */
    private String region;

    /** 근무 형태 (fulltime, contract, parttime, intern) */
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
}
