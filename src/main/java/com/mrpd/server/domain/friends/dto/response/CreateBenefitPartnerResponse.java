package com.mrpd.server.domain.friends.dto.response;

import com.mrpd.server.domain.friends.entity.PartnerCategory;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/**
 * 혜택 파트너 정보 생성 후 응답으로 반환하는 DTO 생성된 혜택 파트너 정보의 주요 필드를 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "혜택 파트너 정보 생성 응답")
@Data
@Builder
public class CreateBenefitPartnerResponse {

    /** 혜택 파트너 ID */
    @Schema(description = "혜택 파트너 ID", example = "1")
    private Long id;

    /** 상호명 */
    @Translate
    @Schema(description = "상호명", example = "맛있는 식당")
    private String businessName;

    @Schema(description = "사업자번호", example = "123-45-67890")
    private String businessNumber;

    @Schema(description = "사업자 인증 이미지 목록")
    private List<LicenseImageResponse> licenseImages;

    @Data
    @Builder
    public static class LicenseImageResponse {
        private Long id;
        private String imagePath;
    }

    /** 업체 카테고리 */
    @Schema(description = "업체 카테고리", example = "FOOD")
    private PartnerCategory category;

    /** 주소 정보 추가 (생성 확인용) */
    @Translate
    @Schema(description = "도로명 주소", example = "김해대로 123")
    private String roadAddress;

    /** 승인 상태 */
    @Schema(description = "승인 상태", example = "PENDING")
    private Status status;

    /** 생성 일시 */
    @Schema(description = "생성 일시", example = "2024-01-01T00:00:00")
    private Instant createdAt;

    private String contactNumber;
    private String businessHours;
    private String photo;
}
