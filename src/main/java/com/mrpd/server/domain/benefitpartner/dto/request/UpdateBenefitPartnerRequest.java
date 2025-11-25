package com.mrpd.server.domain.benefitpartner.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 혜택 파트너 정보 수정을 위한 요청 DTO
 * 기존 혜택 파트너 정보 수정 시 필요한 정보를 담습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "혜택 파트너 정보 수정 요청")
@Getter
public class UpdateBenefitPartnerRequest {

    /** 상호명 */
    @Schema(description = "상호명", example = "맛있는 식당")
    private String businessName;

    /** 대표자 명 */
    @Schema(description = "대표자 명", example = "홍길동")
    private String ceoName;

    /** 업체 카테고리 */
    @Schema(description = "업체 카테고리", example = "음식점")
    private String category;

    /** 지역 및 주소 */
    @Schema(description = "지역 및 주소", example = "서울시 강남구 테헤란로 123")
    private String address;

    /** 연락처 */
    @Schema(description = "연락처", example = "02-1234-5678")
    private String contact;

    /** 제공 혜택 내용 */
    @Schema(description = "제공 혜택 내용", example = "회원 10% 할인")
    private String benefit;

    /** 영업 시간 */
    @Schema(description = "영업 시간", example = "월-일 11:00-22:00")
    private String hours;

    /** 가게 사진 경로 */
    @Schema(description = "가게 사진 경로", example = "/images/restaurant.jpg")
    private String photo;
}

