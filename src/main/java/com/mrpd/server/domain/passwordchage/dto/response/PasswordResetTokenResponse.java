package com.mrpd.server.domain.passwordchage.dto.response;

import java.time.LocalDateTime;

import com.mrpd.server.global.annotation.Translate;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Translate
@Getter
@AllArgsConstructor
public class PasswordResetTokenResponse {

    private final String token;
    private final LocalDateTime expiresAt;
}
