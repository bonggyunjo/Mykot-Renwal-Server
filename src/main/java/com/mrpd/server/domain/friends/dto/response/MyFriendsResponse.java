package com.mrpd.server.domain.friends.dto.response;

import java.time.LocalDateTime;

import com.mrpd.server.global.annotation.Translate;
import lombok.Builder;
import lombok.Getter;

@Translate
@Getter
@Builder
public class MyFriendsResponse {
    private Long id;
    private String businessName;
    private String roadAddress;
    private String photo; // 대표 이미지
    private String status; // PENDING, APPROVED, REJECTED
    private String rejectionReason; // 반려 사유 (중요!)
    private LocalDateTime createdAt;
}
