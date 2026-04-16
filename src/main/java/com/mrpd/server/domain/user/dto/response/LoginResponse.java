package com.mrpd.server.domain.user.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Translate
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "로그인 성공 응답 데이터")
public class LoginResponse {

    @Schema(description = "사용자 고유 식별자(ID)", example = "1")
    private Long id;

    @Schema(description = "사용자 계정 아이디", example = "mrpd123")
    private String accountId;

    @Schema(description = "사용자 닉네임", example = "마이콧매니아")
    private String nickname;

    @Schema(description = "ios/android용 인증 토큰", example = "마이콧매니아")
    private String accessToken;

    @Schema(description = "토큰 갱신용 리프레시 토큰", example = "eyJhbGciOi...")
    private String refreshToken;
}
