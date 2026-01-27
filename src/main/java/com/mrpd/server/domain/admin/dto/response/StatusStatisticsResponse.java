package com.mrpd.server.domain.admin.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * 상태별 통계 정보를 반환하는 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */

@Translate
@Getter
@Builder
@Schema(description = "상태별 통계 응답")
public class StatusStatisticsResponse {

    @Schema(description = "전체 개수", example = "100")
    private long total;

    @Schema(description = "보류중(PENDING) 개수", example = "20")
    private long pending;

    @Schema(description = "승인됨(APPROVED) 개수", example = "60")
    private long approved;

    @Schema(description = "거절됨(REJECTED) 개수", example = "15")
    private long rejected;

    @Schema(description = "정지됨(SUSPENDED) 개수", example = "5")
    private long suspended;

    @Schema(description = "처리 완료 개수 (APPROVED + REJECTED)", example = "75")
    private long processed;

    @Schema(description = "처리율 (처리 완료 / 전체 * 100)", example = "75.0")
    private double processingRate;
}
