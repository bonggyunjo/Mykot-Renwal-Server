package com.mrpd.server.domain.bookmark.dto.response;

import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Translate
@Getter
@Builder
@AllArgsConstructor
@Schema(description = "내 북마크 목록 조회 응답 데이터")
public class MyBookmarkResponse {

    @Schema(description = "북마크한 게시글 목록")
    private List<PostSummaryResponse> posts;

    @Schema(description = "전체 페이지 수", example = "5")
    private int totalPages;

    @Schema(description = "전체 북마크 개수", example = "42")
    private long totalElements;
}
