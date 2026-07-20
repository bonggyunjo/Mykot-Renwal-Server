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

/**
 * 이메일 인증(Verification) 관련 API를 제공하는 컨트롤러 이메일 인증 코드 발송 및 검증 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "이메일 인증 API")
@Slf4j
public class VerificationController {

    private final VerificationService verificationService;

    /**
     * 인증 코드를 이메일로 발송합니다. 입력된 이메일 주소로 인증 코드를 발송합니다.
     *
     * @param requestDto 이메일 주소를 포함한 요청 데이터
     * @return 인증 코드 발송 성공 응답
     */
    @PostMapping("/request-code")
    @Operation(
            summary = "인증 코드 발송",
            description = "인증코드를 이메일로 발송합니다. (type에 'SIGNUP'을 넣으면 가입용, 생략하면 비번찾기용)")
    public RsData<?> requestCode(@Valid @RequestBody EmailRequest requestDto) {
        return verificationService.sendVerificationCode(requestDto.email(), requestDto.type());
    }

    /**
     * 인증 코드를 검증합니다. 이메일과 인증 코드를 확인하여 유효성을 검증합니다.
     *
     * @param requestDto 이메일과 인증 코드를 포함한 요청 데이터
     * @return 인증 코드 검증 성공 응답
     */
    @PostMapping("/verify-code")
    @Operation(summary = "인증 코드 검증", description = "인증코드를 검증합니다.")
    public RsData<?> verifyCode(@Valid @RequestBody VerificationRequest requestDto) {
        return verificationService.verifyCode(requestDto.email(), requestDto.code());
    }
}
