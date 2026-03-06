package com.mrpd.server.domain.localroute.dto.response;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.entity.RouteItem;
import java.util.List;
import java.util.stream.Collectors;
import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class RouteDetailResponse {
    private Long id;
    private Long authorId;
    private String title;
    private String coverImagePath;
    private String duration;
    private String transportation;
    private Integer estimatedBudget;
    private String introduction;
    private String authorName;
    private String userProfileUrl;
    private String targetCompanion;
    private String targetPriority;
    private String targetStay;
    private String targetType;

    private List<RouteItemResponse> items;

    private List<String> tags;

    public static RouteDetailResponse from(Route route, FileStorageService fileStorageService) {
        return RouteDetailResponse.builder()
                .id(route.getId())
                .authorId(route.getUser().getId())
                .title(route.getTitle())
                .coverImagePath(fileStorageService.getRouteImageUrl(route.getCoverImagePath()))
                .duration(route.getDuration())
                .transportation(route.getTransportation().name())
                .estimatedBudget(route.getEstimatedBudget())
                .introduction(route.getIntroduction())
                .items(
                        route.getRouteItems().stream()
                                .map(item -> RouteItemResponse.from(item, fileStorageService))
                                .collect(Collectors.toList()))
                .tags(
                        route.getRouteTags().stream()
                                .map(
                                        tag ->
                                                tag.getTheme() != null
                                                        ? tag.getTheme().getDescription()
                                                        : tag.getTagName())
                                .collect(Collectors.toList()))
                .authorName(route.getUser().getNickname())
                .userProfileUrl(fileStorageService.getProfileImageUrl(route.getUser().getProfile()))
                .targetCompanion(
                        route.getTargetCompanion() != null
                                ? route.getTargetCompanion().name()
                                : null)
                .targetPriority(
                        route.getTargetPriority() != null ? route.getTargetPriority().name() : null)
                .targetStay(route.getTargetStay() != null ? route.getTargetStay().name() : null)
                .targetType(route.getTargetType() != null ? route.getTargetType().name() : null)
                .build();
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class RouteItemResponse {
        private String placeName;
        private String roadAddr;
        private String detailAddr;
        private Double latitude;
        private Double longitude;
        private Integer sequence;
        private String visitTime;
        private String transportMethod;
        private String transportMemo;
        private String content;
        private String tip;
        private List<String> itemImages;

        public static RouteItemResponse from(
                RouteItem item, FileStorageService fileStorageService) {
            return RouteItemResponse.builder()
                    .placeName(item.getPlaceName())
                    .roadAddr(item.getRoadAddr())
                    .detailAddr(item.getDetailAddr())
                    .latitude(item.getLatitude())
                    .longitude(item.getLongitude())
                    .sequence(item.getSequence())
                    .visitTime(item.getVisitTime() != null ? item.getVisitTime().toString() : null)
                    .transportMethod(item.getTransportMethod().name())
                    .transportMemo(item.getTransportMemo())
                    .content(item.getContent())
                    .tip(item.getTip())
                    .itemImages(
                            item.getImages().stream()
                                    .map(
                                            img ->
                                                    fileStorageService.getRouteImageUrl(
                                                            img.getImagePath()))
                                    .collect(Collectors.toList()))
                    .build();
        }
    }
}
