package com.mrpd.server.domain.user.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class UserListResponse {

    private Long id;
    private String accountId;
    private String email;
    private LocalDateTime createdAt;
    private String nickName;
    private String name;
    private String phoneNum;
    private String role;
    private String language;
    private Long totalStayDuration;
}
