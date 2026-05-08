package com.mrpd.server.domain.search.dto;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@Schema(description = "통합 검색 결과 응답")
public class SearchResponse {
    @Schema(description = "도메인 유형", example = "POST")
    private String domainType;

    @Schema(description = "해당 도메인의 PK ID", example = "1")
    private Long domainId;

    @Translate
    @Schema(description = "검색 결과 제목", example = "부산 해운대 맛집 탐방")
    private String title;

    @Translate
    @Schema(description = "검색 결과 본문", example = "여기는 정말 맛있는 곳이에요...")
    private String content;

    @Translate
    @Schema(description = "관련 태그 및 카테고리 정보", example = "REVIEW 맛집 해운대")
    private String tags;

    @Schema(description = "썸네일 이미지 경로", example = "https://...")
    private String imageUrl;

    @Schema(description = "생성 일시", example = "YYYY-MM-DD")
    private LocalDateTime createdAt;
}
