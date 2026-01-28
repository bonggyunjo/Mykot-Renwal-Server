package com.mrpd.server.domain.postlike.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Translate
@Getter
@Builder
@AllArgsConstructor
@Schema(description = "게시글 좋아요 결과 응답")
public class PostLikeResponse {

    @Schema(description = "좋아요 활성화 여부", example = "true")
    private final boolean isActive;

    @Schema(description = "게시글의 총 좋아요 수", example = "15")
    private final long likeCount;
}
