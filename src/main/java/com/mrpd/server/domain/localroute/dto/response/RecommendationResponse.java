package com.mrpd.server.domain.localroute.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RecommendationResponse {
    private List<RouteListResponse> routes;
}
