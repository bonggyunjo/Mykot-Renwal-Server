package com.mrpd.server.domain.user.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * 아이디 찾기 응답 DTO 찾은 아이디를 반환합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */

@Translate
@Getter
@Builder
@Schema(description = "아이디 찾기 성공 응답 데이터")
public class FindAccountIdResponse {

    @Schema(description = "사용자의 계정 아이디 (보안을 위해 일부 마스킹 처리될 수 있음)", example = "mrpd***")
    private String accountId;
}
