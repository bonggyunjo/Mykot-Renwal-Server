package com.mrpd.server.domain.post.dto.request;

import com.mrpd.server.global.validation.NoProfanity;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

/**
 * 게시글 생성 요청 DTO
 * 게시글 생성 및 수정 시 사용됩니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
public class CreatePostRequest {

    /** 게시글 제목 */
    @NotBlank(message = "제목은 필수 입력 값입니다.")
    @NoProfanity(message = "제목에 부적절한 단어가 포함되어 있습니다.")
    private String title;

    /** 게시글 내용 */
    @NotBlank(message = "내용은 필수 입력 값입니다.")
    @NoProfanity(message = "내용에 부적절한 단어가 포함되어 있습니다.")
    private String content;
}
