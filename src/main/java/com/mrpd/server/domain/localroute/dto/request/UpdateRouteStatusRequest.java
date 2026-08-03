package com.mrpd.server.domain.localroute.dto.request;

import com.mrpd.server.domain.localroute.entity.Route;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UpdateRouteStatusRequest {
    private Route.RouteStatus status;
}
