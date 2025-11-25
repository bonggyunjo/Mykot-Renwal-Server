package com.mrpd.server.domain.benefitpartner.dto.response;

import com.mrpd.server.global.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 혜택 파트너 상세 정보를 반환하는 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "혜택 파트너 상세 정보 응답")
@Data
@Builder
public class BenefitPartnerDetailResponse {

    @Schema(description = "혜택 파트너 ID", example = "1")
    private Long id;

    @Schema(description = "상호명", example = "맛있는 식당")
    private String businessName;

    @Schema(description = "대표자 명", example = "홍길동")
    private String ceoName;

    @Schema(description = "업체 카테고리", example = "음식점")
    private String category;

    @Schema(description = "지역 및 주소", example = "서울시 강남구 테헤란로 123")
    private String address;

    @Schema(description = "연락처", example = "02-1234-5678")
    private String contact;

    @Schema(description = "제공 혜택 내용", example = "회원 10% 할인")
    private String benefit;

    @Schema(description = "영업 시간", example = "월-일 11:00-22:00")
    private String hours;

    @Schema(description = "가게 사진 경로", example = "/images/restaurant.jpg")
    private String photo;

    @Schema(description = "승인 상태", example = "PENDING")
    private Status status;

    @Schema(description = "생성 일시", example = "2024-01-01T00:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "수정 일시", example = "2024-01-02T12:00:00")
    private LocalDateTime modifiedAt;
}

