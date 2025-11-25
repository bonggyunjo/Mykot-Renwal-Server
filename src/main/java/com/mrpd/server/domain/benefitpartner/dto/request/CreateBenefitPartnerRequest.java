package com.mrpd.server.domain.benefitpartner.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

/**
 * 혜택 파트너 정보 생성을 위한 요청 DTO
 * 새로운 혜택 파트너 등록 시 필요한 모든 정보를 담습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "혜택 파트너 정보 생성 요청")
@Getter
public class CreateBenefitPartnerRequest {

    /** 상호명 */
    @Schema(description = "상호명", example = "맛있는 식당", required = true)
    @NotBlank(message = "상호명은 필수입니다.")
    private String businessName;

    /** 대표자 명 */
    @Schema(description = "대표자 명", example = "홍길동", required = true)
    @NotBlank(message = "대표자 명은 필수입니다.")
    private String ceoName;

    /** 업체 카테고리 */
    @Schema(description = "업체 카테고리", example = "음식점", required = true)
    @NotBlank(message = "업체 카테고리는 필수입니다.")
    private String category;

    /** 지역 및 주소 */
    @Schema(description = "지역 및 주소", example = "서울시 강남구 테헤란로 123", required = true)
    @NotBlank(message = "지역 및 주소는 필수입니다.")
    private String address;

    /** 연락처 */
    @Schema(description = "연락처", example = "02-1234-5678", required = true)
    @NotBlank(message = "연락처는 필수입니다.")
    private String contact;

    /** 제공 혜택 내용 */
    @Schema(description = "제공 혜택 내용", example = "회원 10% 할인", required = true)
    @NotBlank(message = "제공 혜택 내용은 필수입니다.")
    private String benefit;

    /** 영업 시간 */
    @Schema(description = "영업 시간", example = "월-일 11:00-22:00", required = true)
    @NotBlank(message = "영업 시간은 필수입니다.")
    private String hours;

    /** 가게 사진 경로 */
    @Schema(description = "가게 사진 경로", example = "/images/restaurant.jpg")
    private String photo;
}

