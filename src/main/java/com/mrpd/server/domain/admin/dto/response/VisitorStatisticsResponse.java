package com.mrpd.server.domain.admin.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Translate
@Getter
@Builder
@Schema(description = "방문자 통계 응답")
public class VisitorStatisticsResponse {

    @Schema(description = "오늘 총 방문자 수 (기기 기준)")
    private long todayVisitors;

    @Schema(description = "이번 달 총 방문자 수 (기기 기준)")
    private long monthVisitors;

    @Schema(description = "올해 총 방문자 수 (기기 기준)")
    private long yearVisitors;

    @Schema(description = "오늘 활성 회원 수 (로그인 기준)")
    private long todayLoggedVisitors;

    @Schema(description = "이번 달 활성 회원 수 (로그인 기준)")
    private long monthLoggedVisitors;

    @Schema(description = "올해 활성 회원 수 (로그인 기준)")
    private long yearLoggedVisitors;
}
