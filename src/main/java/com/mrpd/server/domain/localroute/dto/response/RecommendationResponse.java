package com.mrpd.server.domain.localroute.dto.response;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class RecommendationResponse {
    private List<RouteListResponse> routes;
}
