package com.mrpd.server.domain.postcomment.dto.request;

import com.mrpd.server.global.annotation.Translate;
import com.mrpd.server.global.validation.NoProfanity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

/**
 * 댓글 생성 요청 DTO 댓글 생성 및 수정 시 사용됩니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */

@Translate
@Getter
@Schema(description = "댓글 생성 및 수정 요청 데이터")
public class CreateCommentRequest {

    @Schema(description = "댓글 내용", example = "정말 유익한 정보네요! 감사합니다.")
    @NotBlank(message = "댓글 내용은 필수 입력 값입니다.")
    @NoProfanity(message = "댓글에 부적절한 단어가 포함되어 있습니다.")
    private String comment;
}
