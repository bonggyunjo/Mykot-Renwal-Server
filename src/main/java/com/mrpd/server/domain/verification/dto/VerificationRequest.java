package com.mrpd.server.domain.verification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** 이메일 인증 확인 요청 DTO 발송된 인증 코드를 검증할 때 사용합니다. */
@Schema(description = "이메일 인증 확인 요청 데이터")
public record VerificationRequest(
        @Schema(description = "인증을 진행 중인 이메일 주소", example = "user@example.com")
                @Email(message = "유효한 이메일 형식이 아닙니다.")
                @NotBlank(message = "이메일은 필수입니다.")
                String email,
        @Schema(description = "이메일로 발송된 인증 코드 (예: 6자리 숫자)", example = "123456")
                @NotBlank(message = "인증 코드는 필수입니다.")
                String code) {}
