package com.mrpd.server.domain.admin.dto.response;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SiteVisitDto {
    private Long id;
    private String ipAddress;
    private Long userId;
    private LocalDateTime visitedAt;
    private String loginStatus; // "GUEST" or "LOGGED_IN"
}
