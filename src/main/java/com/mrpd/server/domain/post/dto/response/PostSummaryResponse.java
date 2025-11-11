package com.mrpd.server.domain.post.dto.response;

import com.mrpd.server.domain.postcomment.dto.response.PostCommentSummaryResponse;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public class PostSummaryResponse {

    private Long id;
    private String title;
    private String author;
    private LocalDateTime createdAt;
    private String content;

    // 좋아요 수 (활성화된 것만)
    private Long likeCount;

    // 댓글 목록 (최신 N개만, 예: 5개)
    private List<PostCommentSummaryResponse> recentComments;

    // 전체 댓글 수 (선택사항 - "댓글 10개 더보기" 같은 UI에 사용)
    private Long totalCommentCount;
}
