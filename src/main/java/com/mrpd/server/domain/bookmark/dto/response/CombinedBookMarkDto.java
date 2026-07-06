package com.mrpd.server.domain.bookmark.dto.response;

import java.time.LocalDateTime;

public interface CombinedBookMarkDto {
    Long getId();

    String getItemType();

    LocalDateTime getCreatedAt();

    Long getPostId();

    Long getRouteId();

    Long getSupporterId();
}
