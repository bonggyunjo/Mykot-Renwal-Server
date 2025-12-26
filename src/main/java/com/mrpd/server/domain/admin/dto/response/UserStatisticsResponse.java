package com.mrpd.server.domain.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * 유저 통계 정보를 반환하는 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
@Builder
@Schema(description = "유저 통계 응답")
public class UserStatisticsResponse {

    @Schema(description = "전체 유저 수", example = "1000")
    private long totalUsers;

    @Schema(description = "관리자 수", example = "5")
    private long adminCount;

    @Schema(description = "일반 유저 수", example = "995")
    private long userCount;

    @Schema(description = "일간 가입 수", example = "1000")
    private long todayJoinCount;
    @Schema(description = "월간 가입 수", example = "100")
    private long monthJoinCount;
    @Schema(description = "연간 가입 수", example = "10")
    private long yearJoinCount;

    private List<DailyJoinCountDto> weeklyTrend;
    private List<DailyJoinCountDto> monthlyWeeklyTrend;
    private List<DailyJoinCountDto> yearlyMonthlyTrend;
}






