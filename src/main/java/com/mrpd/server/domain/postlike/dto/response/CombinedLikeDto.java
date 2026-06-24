package com.mrpd.server.domain.postlike.dto.response;

import java.time.LocalDateTime;

public interface CombinedLikeDto {
    Long getId();

    String getItemType();

    LocalDateTime getCreatedAt();
}
