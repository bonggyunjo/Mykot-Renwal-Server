package com.mrpd.server.domain.postcomment.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "내 댓글 목록 조회 응답 데이터")
public class MyCommentResponse {

    @Schema(description = "댓글 고유 식별자(ID)", example = "101")
    private Long id;

    @Translate
    @Schema(description = "댓글 내용", example = "좋은 정보 감사합니다!")
    private String comment;

    @Translate
    @Schema(description = "댓글 작성 일시", example = "2026-01-19T15:30:00")
    private Instant createdAt;

    @Schema(description = "해당 댓글이 작성된 게시글 ID", example = "42")
    private Long postId;

    @Translate
    @Schema(description = "해당 댓글이 작성된 게시글 제목", example = "창원 맛집 리스트 공유합니다.")
    private String postTitle;
}
