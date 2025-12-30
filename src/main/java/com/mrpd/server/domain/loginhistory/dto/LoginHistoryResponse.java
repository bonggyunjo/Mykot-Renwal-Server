package com.mrpd.server.domain.loginhistory.dto;

import com.mrpd.server.domain.loginhistory.entity.LoginStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@Schema(description = "로그인 이력 단건 응답")
public class LoginHistoryResponse {

    @Schema(description = "로그인 이력 ID", example = "1")
    private Long id;

    @Schema(description = "사용자 계정 ID", example = "user123")
    private String accountId;

    @Schema(description = "로그인 시 사용한 IP", example = "127.0.0.1")
    private String ip;

    @Schema(description = "접속 User-Agent", example = "Mozilla/5.0 ...")
    private String userAgent;

    @Schema(description = "로그인 상태", example = "SUCCESS")
    private LoginStatus loginStatus;

    @Schema(description = "로그인 실패 사유", example = "INCORRECT_PASSWORD")
    private String failReason;

    @Schema(description = "로그인 시각")
    private LocalDateTime loggedAt;

    @Schema(description = "체류 시간 (초)", example = "3600")
    private Long stayDuration;

    @Schema(description = "마지막 활동 시각")
    private LocalDateTime lastActivityAt;

}


