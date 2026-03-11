package com.mrpd.server.domain.localroute.dto.response;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.entity.RouteItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
@Schema(description = "로컬 루트 목록 응답 정보")
public class RouteListResponse {
    @Schema(description = "루트 ID", example = "1")
    private Long id;

    @Schema(description = "코스 제목")
    private String title;

    @Schema(description = "대표 이미지 URL")
    private String coverImagePath;

    @Schema(description = "소요 시간")
    private String duration;

    @Schema(description = "예상 비용")
    private Integer estimatedBudget;

    @Schema(description = "요약 태그 리스트")
    private List<String> tags;

    @Schema(description = "작성자 닉네임")
    private String authorName;

    @Schema(description = "작성자 프로필 이미지 URL")
    private String userProfileUrl;

    @Schema(description = "방문 장소 이름 리스트")
    private List<String> placeNames;

    @Schema(description = "평균 별점")
    private Double averageRating;

    @Schema(description = "리뷰 개수")
    private Long reviewCount;

    public static RouteListResponse from(Route route, FileStorageService fileStorageService, Double averageRating, Long reviewCount) {
        return RouteListResponse.builder()
                .id(route.getId())
                .title(route.getTitle())
                .coverImagePath(fileStorageService.getRouteImageUrl(route.getCoverImagePath()))
                .duration(route.getDuration())
                .estimatedBudget(route.getEstimatedBudget())
                .authorName(route.getUser().getNickname())
                .userProfileUrl(fileStorageService.getProfileImageUrl(route.getUser().getProfile()))
                .placeNames(
                        route.getRouteItems().stream()
                                .map(RouteItem::getPlaceName)
                                .collect(Collectors.toList()))
                .tags(
                        route.getRouteTags().stream()
                                .map(
                                        tag ->
                                                tag.getTheme() != null
                                                        ? tag.getTheme().getDescription()
                                                        : tag.getTagName())
                                .limit(3)
                                .collect(Collectors.toList()))
                .averageRating(averageRating)
                .reviewCount(reviewCount)
                .build();
    }
}
