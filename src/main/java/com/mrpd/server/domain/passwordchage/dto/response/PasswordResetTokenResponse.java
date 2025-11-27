package com.mrpd.server.domain.passwordchage.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class PasswordResetTokenResponse {

    private final String token;
    private final LocalDateTime expiresAt;
}

