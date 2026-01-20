package com.mrpd.server.domain.passwordchage.dto.response;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PasswordResetTokenResponse {

    private final String token;
    private final LocalDateTime expiresAt;
}
