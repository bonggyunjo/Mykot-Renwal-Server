package com.mrpd.server.domain.post.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public class CreatePostResponse {

    private Long id;
    private String title;
    private String content;
    private LocalDateTime createdAt;

}
