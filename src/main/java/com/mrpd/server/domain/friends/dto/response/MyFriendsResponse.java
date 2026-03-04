package com.mrpd.server.domain.friends.dto.response;

import com.mrpd.server.global.annotation.Translate;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Translate
@Getter
@Builder
public class MyFriendsResponse {
    private Long id;
    private String businessName;
    private String roadAddress;
    private String photo;
    private String status;
    private String rejectionReason;
    private LocalDateTime createdAt;
}
