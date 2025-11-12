package com.mrpd.server.domain.postcomment.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public class PostCommentSummaryResponse {

    private Long id;
    private String comment;
    private String author;  // 작성자 닉네임
    private LocalDateTime createdAt;

}
