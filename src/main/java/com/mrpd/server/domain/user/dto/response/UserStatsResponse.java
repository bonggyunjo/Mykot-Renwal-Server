package com.mrpd.server.domain.user.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Translate
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "사용자 활동 통계 응답 데이터")
public class UserStatsResponse {

    @Schema(description = "사용자가 작성한 총 게시글 수", example = "15")
    private long postCount;

    @Schema(description = "사용자가 작성한 총 댓글 수", example = "42")
    private long commentCount;

    @Schema(description = "사용자가 받은(또는 누른) 총 좋아요 수", example = "128")
    private long likeCount;

    @Schema(description = "사용자가 작성한 총 루트  수", example = "10")
    private long routeCount;
}
