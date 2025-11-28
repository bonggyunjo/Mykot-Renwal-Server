package com.mrpd.server.domain.passwordchage.controller;

import com.mrpd.server.domain.passwordchage.dto.request.PasswordResetConfirmRequest;
import com.mrpd.server.domain.passwordchage.dto.request.PasswordResetRequest;
import com.mrpd.server.domain.passwordchage.dto.response.PasswordResetTokenResponse;
import com.mrpd.server.domain.passwordchage.service.PasswordResetService;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/password")
@RequiredArgsConstructor
@Tag(name = "비밀번호 찾기 API")
@Slf4j
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @PostMapping("/reset")
    @Operation(summary = "비밀번호 재설정 토큰 발급", description = "이메일을 검증하고 비밀번호 재설정 토큰을 발급합니다.")
    public RsData<PasswordResetTokenResponse> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        return passwordResetService.createPasswordResetToken(request);
    }

    @PostMapping("/reset/confirm")
    @Operation(summary = "비밀번호 재설정", description = "발급받은 토큰을 검증하고 새 비밀번호로 변경합니다.")
    public RsData<?> resetPassword(@Valid @RequestBody PasswordResetConfirmRequest request) {
        return passwordResetService.resetPassword(request);
    }
}

