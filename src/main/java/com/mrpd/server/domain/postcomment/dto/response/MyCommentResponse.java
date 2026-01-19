package com.mrpd.server.domain.postcomment.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MyCommentResponse {
    private Long id;
    private String comment;
    private LocalDateTime createdAt;
    private Long postId;
    private String postTitle;
}