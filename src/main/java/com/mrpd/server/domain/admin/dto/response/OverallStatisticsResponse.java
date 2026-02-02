package com.mrpd.server.domain.admin.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * 전체 통계 정보를 반환하는 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Translate
@Getter
@Builder
@Schema(description = "전체 통계 응답")
public class OverallStatisticsResponse {

    @Schema(description = "유저 통계")
    private UserStatisticsResponse userStatistics;

    @Schema(description = "전문가 통계")
    private StatusStatisticsResponse expertStatistics;

    @Schema(description = "구인 구직 통계")
    private StatusStatisticsResponse jobOfferStatistics;

    @Schema(description = "베네핏 파트너 통계")
    private StatusStatisticsResponse partnerStatistics;

    @Schema(description = "로컬메이트 통계")
    private StatusStatisticsResponse supporterStatistics;
}
