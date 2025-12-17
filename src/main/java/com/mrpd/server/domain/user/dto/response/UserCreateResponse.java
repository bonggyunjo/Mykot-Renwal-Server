package com.mrpd.server.domain.user.dto.response;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UserCreateResponse {

    private String accountId;
    private String nickname;
    private String name;
}
