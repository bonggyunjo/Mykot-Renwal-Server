package com.mrpd.server.domain.user.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.annotation.Translate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Translate
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserWithdrawRequest {
    @JsonProperty("password")
    private String password;

    @JsonProperty("reasonType")
    private User.WithdrawalReasonType reasonType;

    @JsonProperty("detailReason")
    private String detailReason;
}
