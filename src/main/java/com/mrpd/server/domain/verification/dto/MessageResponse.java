package com.mrpd.server.domain.verification.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "단일 메시지 응답 데이터")
public record MessageResponse(
        @Schema(description = "성공 또는 안내 메시지 내용", example = "인증번호가 발송되었습니다.")
        String message
) {
}