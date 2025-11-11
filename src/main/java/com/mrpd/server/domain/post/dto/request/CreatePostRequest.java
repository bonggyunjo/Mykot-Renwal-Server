package com.mrpd.server.domain.post.dto.request;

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
    private String title;

    /** 게시글 내용 */
    private String content;
}
