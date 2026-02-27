package com.mrpd.server.domain.user.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Translate
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "로그인 요청 데이터")
public class LoginRequest {

    @Schema(description = "사용자 로그인 아이디", example = "mrpd123")
    private String accountId;

    @Schema(description = "사용자 비밀번호", example = "password123!")
    private String password;

    @Schema(description = "로그인 유지 여부", example = "false")
    private boolean keepLogin;
}
