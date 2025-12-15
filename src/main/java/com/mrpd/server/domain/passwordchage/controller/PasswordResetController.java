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

/**
 * 비밀번호 재설정(PasswordReset) 관련 API를 제공하는 컨트롤러
 * 비밀번호 재설정 토큰 발급 및 비밀번호 재설정 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/password")
@RequiredArgsConstructor
@Tag(name = "비밀번호 찾기 API")
@Slf4j
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    /**
     * 비밀번호 재설정 토큰을 발급합니다.
     * 이메일을 검증하고 비밀번호 재설정 토큰을 이메일로 발송합니다.
     *
     * @param request 비밀번호 재설정 요청 데이터 (이메일 포함)
     * @return 비밀번호 재설정 토큰 응답 데이터
     */
    @PostMapping("/reset")
    @Operation(summary = "비밀번호 재설정 토큰 발급", description = "이메일을 검증하고 비밀번호 재설정 토큰을 발급합니다.")
    public RsData<PasswordResetTokenResponse> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        return passwordResetService.createPasswordResetToken(request);
    }

    /**
     * 비밀번호를 재설정합니다.
     * 발급받은 토큰을 검증하고 새 비밀번호로 변경합니다.
     *
     * @param request 비밀번호 재설정 확인 요청 데이터 (토큰, 새 비밀번호 포함)
     * @return 비밀번호 재설정 성공 응답
     */
    @PostMapping("/reset/confirm")
    @Operation(summary = "비밀번호 재설정", description = "발급받은 토큰을 검증하고 새 비밀번호로 변경합니다.")
    public RsData<?> resetPassword(@Valid @RequestBody PasswordResetConfirmRequest request) {
        return passwordResetService.resetPassword(request);
    }
}

