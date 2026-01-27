package com.mrpd.server.domain.post.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;

/**
 * 게시글 페이지네이션 응답 DTO 게시글 목록 조회 시 페이지네이션 정보를 포함하여 반환합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */

@Translate
@Builder
@Schema(description = "게시글 목록 페이징 응답 데이터")
public record PostPageResponse(
        @Schema(description = "게시글 요약 정보 목록") List<PostSummaryResponse> posts,
        @Schema(description = "현재 페이지 번호 (1부터 시작)", example = "1") int currentPage,
        @Schema(description = "전체 페이지 수", example = "10") int totalPages,
        @Schema(description = "전체 게시글 개수", example = "95") long totalElements,
        @Schema(description = "첫 페이지 여부", example = "true") boolean isFirst,
        @Schema(description = "마지막 페이지 여부", example = "false") boolean isLast) {}
