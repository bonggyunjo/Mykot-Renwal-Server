package com.mrpd.server.domain.userblock.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserBlockResponse {
    private Long id; // block id
    private Long blockedUserId;
    private String nickname;
    private String profileUrl;
}
