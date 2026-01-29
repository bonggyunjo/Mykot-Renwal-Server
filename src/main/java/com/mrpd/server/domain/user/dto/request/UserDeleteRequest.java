package com.mrpd.server.domain.user.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Translate
@Getter
@NoArgsConstructor
@Schema(description = "회원 탈퇴 요청 데이터")
public class UserDeleteRequest {

    @Schema(description = "본인 확인을 위한 현재 비밀번호", example = "password123!")
    private String password;

    public UserDeleteRequest(String password) {
        this.password = password;
    }
}
