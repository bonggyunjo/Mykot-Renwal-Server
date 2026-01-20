package com.mrpd.server.domain.post.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PostCategory {
    GENERAL("일반"),
    QNA("질문/답변"),
    DAILY("일상공유"),
    INFO("정보공유"),
    REVIEW("프렌즈 후기");

    private final String name;
}
