package com.mrpd.server.domain.postcomment.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MyCommentResponse {
    private Long id;            // 댓글 ID
    private String comment;     // 댓글 내용
    private LocalDateTime createdAt; // 작성일
    private Long postId;        // 이동할 게시글 ID
    private String postTitle;   // 표시할 게시글 제목
}