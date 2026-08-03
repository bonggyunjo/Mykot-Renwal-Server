package com.mrpd.server.domain.localroute.dto.response;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.entity.RouteItem;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Builder
@AllArgsConstructor
@Schema(description = "로컬 루트 목록 응답 정보")
public class RouteListResponse {
    @Schema(description = "루트 ID", example = "1")
    private Long id;

    @Translate
    @Schema(description = "코스 제목")
    private String title;

    @Schema(description = "대표 이미지 URL")
    private String coverImagePath;

    @Schema(description = "코스 내부 이미지 URL 리스트 (최대 4장)")
    private List<String> imagePaths;

    @Translate
    @Schema(description = "소요 시간")
    private String duration;

    @Schema(description = "예상 비용")
    private Integer estimatedBudget;

    @Translate
    @Schema(description = "요약 태그 리스트")
    private List<String> tags;

    @Translate(type = Translate.TranslationType.NICKNAME)
    @Setter
    @Schema(description = "작성자 닉네임")
    private String authorName;

    @Schema(description = "작성자 프로필 이미지 URL")
    private String userProfileUrl;

    @Translate
    @Schema(description = "방문 장소 이름 리스트")
    private List<String> placeNames;

    @Schema(description = "평균 별점")
    private Double averageRating;

    @Schema(description = "리뷰 개수")
    private Long reviewCount;

    @Schema(description = "좋아요 개수")
    private Long likeCount;

    @Schema(description = "현재 사용자 좋아요 여부")
    private Boolean isLiked;

    @Schema(description = "최종 수정일", example = "2026-05-22T13:39:00")
    private Instant modifiedAt;

    private boolean isDraft;

    private Boolean isBookmarked;

    @Schema(description = "코스 노출 상태 (APPROVED, PAUSED)")
    private Route.RouteStatus status;

    public static RouteListResponse from(
            Route route,
            FileStorageService fileStorageService,
            Double averageRating,
            Long reviewCount,
            Long likeCount,
            Boolean isLiked,
            Boolean isBookmarked,
            String userProfileUrl) {

        List<String> transformedImages =
                route.getHoverImagePaths().stream()
                        .map(fileStorageService::getRouteImageUrl)
                        .limit(4)
                        .toList();

        return RouteListResponse.builder()
                .id(route.getId())
                .title(route.getTitle())
                .coverImagePath(fileStorageService.getRouteImageUrl(route.getCoverImagePath()))
                .imagePaths(transformedImages)
                .duration(route.getDuration())
                .estimatedBudget(route.getEstimatedBudget())
                .authorName(null)
                .userProfileUrl(userProfileUrl)
                .modifiedAt(route.getModifiedAt())
                .isDraft(route.isDraft())
                .status(route.getStatus())
                .placeNames(
                        route.getRouteItems().stream()
                                .map(RouteItem::getPlaceName)
                                .collect(Collectors.toList()))
                .tags(
                        route.getRouteTags().stream()
                                .map(
                                        tag ->
                                                tag.getTheme() != null
                                                        ? tag.getTheme().name()
                                                        : tag.getTagName())
                                .limit(3)
                                .collect(Collectors.toList()))
                .averageRating(averageRating)
                .reviewCount(reviewCount)
                .likeCount(likeCount)
                .isLiked(isLiked)
                .isBookmarked(isBookmarked)
                .build();
    }

    @Getter
    @AllArgsConstructor
    public static class SitemapDto {
        private Long id;
        private Instant modifiedAt;
    }
}
