package com.mrpd.server.domain.localroute.dto.response;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.entity.RouteItem;
import com.mrpd.server.domain.localroute.repository.RouteItemLikeRepository;
import com.mrpd.server.domain.supporter.entity.PartnerType;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class RouteDetailResponse {
    private Long id;
    private Long authorId;
    @Translate private String title;
    private String coverImagePath;
    @Translate private String duration;
    private Integer estimatedBudget;
    @Translate private String introduction;
    private String authorName;
    private String userProfileUrl;

    @Translate private List<RouteItemResponse> items;

    @Translate private List<String> tags;

    private Double averageRating;
    private Long reviewCount;

    private Long likeCount;
    private Boolean isLiked;

    private Boolean isBookmarked;

    private Long supporterId;

    private Status status;
    private PartnerType partnerType;

    private Route.RegistrationType registrationType;

    public static RouteDetailResponse from(
            Route route,
            FileStorageService fileStorageService,
            Double averageRating,
            Long reviewCount,
            Long likeCount,
            Boolean isLiked,
            Boolean isBookmarked,
            String userProfileUrl,
            Long supporterId,
            Status status,
            PartnerType partnerType,
            RouteItemLikeRepository routeItemLikeRepository,
            Long currentUserId) {
        return RouteDetailResponse.builder()
                .id(route.getId())
                .authorId(route.getUser().getId())
                .title(route.getTitle())
                .coverImagePath(fileStorageService.getRouteImageUrl(route.getCoverImagePath()))
                .duration(route.getDuration())
                .estimatedBudget(route.getEstimatedBudget())
                .introduction(route.getIntroduction())
                .items(
                        route.getRouteItems().stream()
                                .map(
                                        item -> {
                                            long itemLikeCount =
                                                    routeItemLikeRepository
                                                            .countByRouteItemIdAndIsActiveTrue(
                                                                    item.getId());
                                            boolean isItemLiked =
                                                    currentUserId != null
                                                            && routeItemLikeRepository
                                                                    .existsByRouteItemIdAndUserIdAndIsActiveTrue(
                                                                            item.getId(),
                                                                            currentUserId);

                                            return RouteItemResponse.from(
                                                    item,
                                                    fileStorageService,
                                                    itemLikeCount,
                                                    isItemLiked);
                                        })
                                .collect(Collectors.toList()))
                .tags(
                        route.getRouteTags().stream()
                                .map(
                                        tag ->
                                                tag.getTheme() != null
                                                        ? tag.getTheme().name()
                                                        : tag.getTagName())
                                .collect(Collectors.toList()))
                .authorName(route.getUser().getNickname())
                .userProfileUrl(userProfileUrl)
                .averageRating(averageRating)
                .reviewCount(reviewCount)
                .likeCount(likeCount)
                .isLiked(isLiked)
                .isBookmarked(isBookmarked)
                .supporterId(supporterId)
                .status(status)
                .partnerType(partnerType)
                .registrationType(route.getRegistrationType())
                .build();
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class RouteItemResponse {
        private Long id;
        @Translate private String placeName;
        @Translate private String roadAddr;
        @Translate private String detailAddr;
        private Double latitude;
        private Double longitude;
        private Integer sequence;
        @Translate private String visitTime;
        private String transportMethod;
        @Translate private String transportMemo;
        @Translate private String content;
        @Translate private String tip;
        private List<String> itemImages;
        private String linkUrl;
        @Translate private String spendingTime;
        private Integer expense;
        private String durationToNext;
        private Integer transportExpense;
        private long likeCount;
        private boolean isLiked;

        public static RouteItemResponse from(
                RouteItem item,
                FileStorageService fileStorageService,
                long likeCount,
                boolean isLiked) {
            List<String> imageUrls = new ArrayList<>();
            if (item.getImages() != null) {
                imageUrls =
                        item.getImages().stream()
                                .map(img -> fileStorageService.getRouteImageUrl(img.getImagePath()))
                                .toList();
            }

            return RouteItemResponse.builder()
                    .id(item.getId())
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
                    .itemImages(imageUrls)
                    .linkUrl(item.getLinkUrl())
                    .spendingTime(item.getSpendingTime())
                    .expense(item.getExpense())
                    .durationToNext(item.getDurationToNext())
                    .transportExpense(item.getTransportExpense())
                    .likeCount(likeCount)
                    .isLiked(isLiked)
                    .build();
        }
    }
}
