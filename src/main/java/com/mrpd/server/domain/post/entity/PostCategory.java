package com.mrpd.server.domain.post.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PostCategory {
    UNDEFINED("미지정"),
    QNA("질문/답변"),
    DAILY("코스를 부탁해"),
    REVIEW("후기"),
    NOTICE("공지사항");

    private final String name;
}
