package com.mrpd.server.domain.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStatsResponse {
    private long postCount;    // 내가 쓴 글 수
    private long commentCount; // 내가 쓴 댓글 수
    private long likeCount;    // 내가 좋아요 한 글 수
}