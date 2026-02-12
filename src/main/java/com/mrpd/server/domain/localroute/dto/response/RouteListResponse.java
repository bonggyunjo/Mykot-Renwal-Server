package com.mrpd.server.domain.localroute.dto.response;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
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

    public static RouteListResponse from(Route route, FileStorageService fileStorageService) {
        return RouteListResponse.builder()
                .id(route.getId())
                .title(route.getTitle())
                .coverImagePath(fileStorageService.getRouteImageUrl(route.getCoverImagePath()))
                .duration(route.getDuration())
                .estimatedBudget(route.getEstimatedBudget())
                .tags(
                        route.getRouteTags().stream()
                                .map(
                                        tag ->
                                                tag.getTheme() != null
                                                        ? tag.getTheme().getDescription()
                                                        : tag.getTagName())
                                .limit(3)
                                .collect(Collectors.toList()))
                .build();
    }
}
