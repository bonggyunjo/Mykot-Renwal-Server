package com.mrpd.server.domain.post.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.post.entity.PostCategory;
import com.mrpd.server.domain.postcomment.dto.response.PostCommentSummaryResponse;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 게시글 요약 정보 응답 DTO
 * 게시글 목록 조회 및 상세 조회 시 사용됩니다.
 * 댓글, 좋아요, 이미지, 동영상 정보를 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Builder
@Getter
public class PostSummaryResponse {

    /** 게시글 ID */
    private Long id;

    /** 게시글 제목 */
    private String title;

    private Long userId;
    /** 작성자 닉네임 */
    private String author;
    private String authorProfile;

    /** 생성 일시 */
    private LocalDateTime createdAt;

    /** 게시글 내용 */
    private String content;

    /** 카테고리 한글명 추가 */
    private String categoryName;

    /** 카테고리 코드 추가 */
    private PostCategory category;

    /** 좋아요 수 (활성화된 것만) - 댓글/좋아요 기능 확장 시 사용 */
    private Long likeCount;

    /** 댓글 목록 (최신 N개만, 예: 5개) - 댓글/좋아요 기능 확장 시 사용 */
    private List<PostCommentSummaryResponse> recentComments;

    /** 전체 댓글 수 (선택사항 - "댓글 10개 더보기" 같은 UI에 사용) - 댓글/좋아요 기능 확장 시 사용 */
    private Long totalCommentCount;

    /** 게시글 이미지 URL 목록 */
    private List<String> imageUrls;

    /** 게시글 동영상 URL 목록 */
    private List<String> videoUrls;

    @JsonProperty("isBookmarked")
    private boolean isBookmarked;

    @JsonProperty("isLiked")
    private boolean isLiked;

    private long viewCount;

    /** 리뷰 별점 (1~5) */
    private Integer rating;

    /** 리뷰 대상 매장 ID */
    private Long friendsId;

    /** 커뮤니티 노출 여부 */
    private boolean isShared;
}
