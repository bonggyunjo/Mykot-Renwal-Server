package com.mrpd.server.domain.admin.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Translate
@Getter
@AllArgsConstructor
@Schema(description = "일자별 신규 회원가입 통계 데이터")
public class DailyJoinCountDto {

    @Schema(description = "가입 일자", example = "2026-01-19")
    private String date;

    @Schema(description = "해당 일자의 가입자 수", example = "25")
    private long count;
}
