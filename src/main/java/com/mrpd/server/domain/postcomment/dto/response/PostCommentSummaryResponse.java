package com.mrpd.server.domain.postcomment.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/** 댓글 요약 정보 응답 DTO 댓글 목록 조회 및 게시글 조회 시 댓글 정보를 포함할 때 사용됩니다. */
@Builder
@Getter
@Schema(description = "게시글 댓글 요약 정보 응답 데이터")
public class PostCommentSummaryResponse {

    @Schema(description = "댓글 고유 식별자(ID)", example = "101")
    private Long id;

    @Schema(description = "작성자 고유 식별자(ID)", example = "5")
    private Long userId;

    @Translate
    @Schema(description = "댓글 내용", example = "정말 유익한 정보네요! 감사합니다.")
    private String comment;

    @Translate(type = Translate.TranslationType.NICKNAME)
    @Schema(description = "작성자 닉네임", example = "마이콧매니아")
    private String author;

    @Schema(description = "댓글 작성 일시", example = "2026-01-19T16:00:00")
    private Instant createdAt;

    @Schema(description = "작성자 프로필 이미지 URL", example = "https://api.mykot.com/profiles/user5.jpg")
    private String authorProfile;

    @Schema(description = "서포터즈 가입 여부(isMate)", example = "true")
    private boolean isMate;

    @Schema(description = "서포터즈 고유 식별자(ID)", example = "10")
    private Long mateId;
}
