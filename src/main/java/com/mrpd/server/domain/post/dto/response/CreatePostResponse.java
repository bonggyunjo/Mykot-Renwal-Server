package com.mrpd.server.domain.post.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 게시글 생성/수정 응답 DTO 게시글 생성 및 수정 시 반환되는 응답 데이터입니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Translate
@Builder
@Getter
@Schema(description = "게시글 생성 및 수정 응답 데이터")
public class CreatePostResponse {

    @Schema(description = "생성/수정된 게시글의 고유 식별자(ID)", example = "1")
    private Long id;

    @Schema(description = "게시글 내용", example = "오늘 다녀왔는데 분위기도 좋고 서비스도 친절해서 너무 좋았어요.")
    private String content;

    @Schema(description = "게시글 생성 일시", example = "2026-01-19T17:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "업로드된 게시글 이미지 URL 목록")
    private List<String> imageUrls;

    @Schema(description = "업로드된 게시글 동영상 URL 목록")
    private List<String> videoUrls;

    @Schema(description = "리뷰 별점 (1~5 사이 정수, 리뷰일 경우 반환)", example = "5")
    private Integer rating;

    @Schema(description = "연관 혜택 파트너(Friends) ID", example = "10")
    private Long friendsId;

    @Schema(description = "커뮤니티 동시 등록 여부", example = "true")
    @JsonProperty("isShared")
    private boolean isShared;

    @Schema(description = "선택된 리뷰 키워드 목록", example = "['taste', 'kind']")
    private List<String> selectedKeywords;

    @Schema(description = "로컬 루트 ID", example = "10")
    private Long routeId;

    @Schema(description = "로컬 메이트 ID", example = "10")
    private Long mateId;

    @Schema(description = "태그", example = "맛집정보")
    private String tags;

    @Getter
    @AllArgsConstructor
    @Builder
    public static class SitemapDto {
        private Long id;
        private LocalDateTime modifiedAt;
    }
}
