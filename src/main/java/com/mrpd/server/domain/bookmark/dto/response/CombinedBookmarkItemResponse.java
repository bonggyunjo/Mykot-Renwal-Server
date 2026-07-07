package com.mrpd.server.domain.bookmark.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
@Schema(description = "통합 북마크 단건 상세 정보")
public class CombinedBookmarkItemResponse {

    @Schema(description = "북마크 식별자 ID (book_mark 테이블의 PK)")
    private Long id;

    @Schema(description = "북마크 타입", example = "COMMUNITY / ROUTE")
    private String itemType;

    @Schema(description = "북마크 등록 일시")
    private LocalDateTime createdAt;

    @Schema(description = "커뮤니티 게시글 세부 데이터")
    private Object postDetail;

    @Schema(description = "여행 코스 세부 데이터")
    private Object routeDetail;

    @Schema(description = "여행 친구 세부 데이터")
    private Object supporterDetail;
}
