package com.mrpd.server.domain.passwordchage.dto.response;

import com.mrpd.server.global.annotation.Translate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Translate
@Getter
@AllArgsConstructor
public class PasswordResetTokenResponse {

    private final String token;
    private final LocalDateTime expiresAt;
}
