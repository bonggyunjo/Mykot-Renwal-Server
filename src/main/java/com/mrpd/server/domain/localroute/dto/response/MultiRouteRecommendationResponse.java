package com.mrpd.server.domain.localroute.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class MultiRouteRecommendationResponse {
    private List<RouteListResponse> byLikes;
    private List<RouteListResponse> byLatest;
    private List<RouteListResponse> byBookmarks;
    private List<RouteListResponse> byReviews;
    private List<RouteListResponse> byRatings;
}