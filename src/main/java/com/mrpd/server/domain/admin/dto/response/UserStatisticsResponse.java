package com.mrpd.server.domain.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

/**
 * 유저 통계 정보를 반환하는 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
@Builder
@Schema(description = "유저 통계 응답 데이터")
public class UserStatisticsResponse {

    @Schema(description = "전체 유저 수", example = "1000")
    private long totalUsers;

    @Schema(description = "관리자 수", example = "5")
    private long adminCount;

    @Schema(description = "일반 유저 수", example = "995")
    private long userCount;

    @Schema(description = "일간 가입 수 (오늘)", example = "15")
    private long todayJoinCount;

    @Schema(description = "월간 가입 수 (당월)", example = "350")
    private long monthJoinCount;

    @Schema(description = "연간 가입 수 (당해)", example = "4200")
    private long yearJoinCount;

    @Schema(description = "최근 7일간의 일별 가입 추세 데이터")
    private List<DailyJoinCountDto> weeklyTrend;

    @Schema(description = "최근 4주간의 주별 가입 추세 데이터")
    private List<DailyJoinCountDto> monthlyWeeklyTrend;

    @Schema(description = "최근 1년간의 월별 가입 추세 데이터")
    private List<DailyJoinCountDto> yearlyMonthlyTrend;

    @Schema(description = "일간 활성 이용자 수 (DAU)", example = "150")
    private long dau;

    @Schema(description = "월간 활성 이용자 수 (MAU)", example = "1200")
    private long mau;

    @Schema(description = "평균 체류 시간 (단위: 초)", example = "450.5")
    private Double averageStayDuration;
}
