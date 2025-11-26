package com.mrpd.server.domain.loginhistory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@Schema(description = "로그인 이력 페이지 응답")
public class LoginHistoryPageResponse {

    @Schema(description = "로그인 이력 목록")
    private List<LoginHistoryResponse> histories;

    @Schema(description = "현재 페이지 (1부터 시작)", example = "1")
    private int currentPage;

    @Schema(description = "전체 페이지 수", example = "5")
    private int totalPages;

    @Schema(description = "전체 데이터 개수", example = "42")
    private long totalElements;

    @Schema(description = "첫 페이지 여부")
    private boolean first;

    @Schema(description = "마지막 페이지 여부")
    private boolean last;
}


