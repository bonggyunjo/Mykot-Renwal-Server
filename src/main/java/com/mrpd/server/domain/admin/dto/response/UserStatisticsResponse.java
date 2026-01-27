package com.mrpd.server.domain.admin.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.*;

/**
 * 유저 통계 정보를 반환하는 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */

@Translate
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

    @Schema(
            description = "탈퇴 사유별 통계 (순서: 이용빈도, 콘텐츠부족, UI불편, 타서비스이용, 보안우려, 기타)",
            example = "[15, 10, 25, 5, 2, 8]")
    private List<Long> withdrawalReasonCounts;

    @Schema(
            description = "최근 기타 탈퇴 사유 의견 리스트 (최대 10개)",
            example =
                    "[{\"content\": \"기능이 너무 복잡해서 적응하기 힘들어요.\", \"date\": \"2026-01-23\", \"userRole\": \"USER\"}]")
    private List<OtherReasonDto> recentOtherReasons;

    @Getter
    @Builder
    @Schema(description = "기타 탈퇴 사유 상세 정보")
    public static class OtherReasonDto {
        @Schema(description = "사용자가 직접 작성한 상세 사유", example = "기능이 너무 복잡해요.")
        private String content;

        @Schema(description = "탈퇴 일자", example = "2026-01-23")
        private String date;

        @Schema(description = "탈퇴 당시 사용자 권한", example = "USER")
        private String userRole;
    }
}
