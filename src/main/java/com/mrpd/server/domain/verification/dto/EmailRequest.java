package com.mrpd.server.domain.verification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "이메일 인증 요청 데이터")
public record EmailRequest(
        @Schema(description = "인증 번호를 받을 이메일 주소", example = "user@example.com")
                @Email(message = "유효한 이메일 형식이 아닙니다.")
                @NotBlank(message = "이메일은 필수입니다.")
                String email,
        @Schema(description = "요청 타입 (SIGNUP, RESET 등)", example = "SIGNUP", nullable = true)
                String type) {}
