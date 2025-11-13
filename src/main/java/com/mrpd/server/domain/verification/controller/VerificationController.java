package com.mrpd.server.domain.verification.controller;

import com.mrpd.server.domain.verification.dto.EmailRequest;
import com.mrpd.server.domain.verification.dto.VerificationRequest;
import com.mrpd.server.domain.verification.service.VerificationService;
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
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "이메일 인증 API")
@Slf4j
public class VerificationController {

    private final VerificationService verificationService;

    @PostMapping("/request-code")
    @Operation(summary = "인증 코드 발송", description = "인증코드를 이메일로 발송하는 로직")
    public RsData<?> requestCode(@Valid @RequestBody EmailRequest requestDto) {

        return verificationService.sendVerificationCode(requestDto.email());
    }

    @PostMapping("/verify-code")
    @Operation(summary = "인증 코드 검증", description = "인증코드를 검증하는 로직")
    public RsData<?> verifyCode(@Valid @RequestBody VerificationRequest requestDto) {

        // 예외가 발생하지 않으면 성공
        return verificationService.verifyCode(requestDto.email(), requestDto.code());
    }
}
