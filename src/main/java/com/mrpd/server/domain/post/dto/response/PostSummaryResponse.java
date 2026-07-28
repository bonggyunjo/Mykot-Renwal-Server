package com.mrpd.server.domain.post.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.post.entity.PostCategory;
import com.mrpd.server.domain.postcomment.dto.response.PostCommentSummaryResponse;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

/** 게시글 요약 정보 응답 DTO 게시글 목록 조회 및 상세 조회 시 사용됩니다. */
@Builder
@Getter
@Schema(description = "게시글 요약 및 상세 정보 응답 데이터")
public class PostSummaryResponse {

    @Schema(description = "게시글 고유 식별자(ID)", example = "1")
    private Long id;

    @Schema(description = "작성자 고유 식별자(ID)", example = "5")
    private Long userId;

    @Translate(type = Translate.TranslationType.NICKNAME)
    @Schema(description = "작성자 닉네임", example = "마이콧매니아")
    private String author;

    @Schema(description = "작성자 프로필 이미지 URL", example = "https://api.mykot.com/profiles/user5.jpg")
    private String authorProfile;

    @Schema(description = "게시글 생성 일시", example = "2026-01-19T17:00:00")
    private Instant createdAt;

    @Translate
    @Schema(description = "게시글 내용", example = "오늘 다녀왔는데 분위기도 좋고 서비스도 친절해서 너무 좋았어요.")
    private String content;

    @Translate
    @Schema(description = "카테고리 한글명", example = "리뷰")
    private String categoryName;

    @Schema(description = "카테고리 코드 (QNA, DAILY, INFO, REVIEW)", example = "REVIEW")
    private PostCategory category;

    @Schema(description = "좋아요 수", example = "24")
    private Long likeCount;

    @Schema(description = "최신 댓글 목록 (최대 5개)")
    private List<PostCommentSummaryResponse> recentComments;

    @Schema(description = "전체 댓글 수", example = "12")
    private Long totalCommentCount;

    @Schema(description = "게시글 이미지 URL 목록")
    private List<String> imageUrls;

    @Schema(description = "게시글 동영상 URL 목록")
    private List<String> videoUrls;

    @Schema(description = "현재 로그인한 유저의 북마크 여부", example = "true")
    @JsonProperty("isBookmarked")
    private boolean isBookmarked;

    @Schema(description = "현재 로그인한 유저의 좋아요 여부", example = "false")
    @JsonProperty("isLiked")
    private boolean isLiked;

    @Schema(description = "조회수", example = "156")
    private long viewCount;

    @Schema(description = "리뷰 별점 (1~5)", example = "5")
    private Integer rating;

    @Schema(description = "리뷰 대상 매장(Friends) 고유 식별자(ID)", example = "10")
    private Long friendsId;

    @Schema(description = "커뮤니티 동시 노출 여부", example = "true")
    @JsonProperty("isShared")
    private boolean isShared;

    @Translate private List<String> selectedKeywords;

    @Schema(description = "리뷰 대상 루트 고유 식별자(ID)", example = "10")
    private Long routeId;

    @Schema(description = "리뷰 대상 메이트 고유 식별자(ID)", example = "10")
    private Long mateId;

    @Translate
    @Schema(description = "태그", example = "맛집정보")
    private List<String> tags;

    @Schema(description = "후기 원본 아이템 썸네일 URL")
    private String referenceImageUrl;

    @Schema(description = "후기 원본 아이템 다중 이미지 URL 목록")
    private List<String> referenceImageUrls;
}
