package com.mrpd.server.domain.passwordchage.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Translate
@Getter
@NoArgsConstructor
@Schema(description = "비밀번호 재설정 요청 데이터")
public class PasswordResetRequest {

    @Schema(description = "비밀번호 재설정 링크를 받을 계정의 이메일 주소", example = "user@example.com")
    @Email(message = "유효한 이메일 주소를 입력해주세요.")
    @NotBlank(message = "이메일은 필수 입력 값입니다.")
    private String email;

    public PasswordResetRequest(String email) {
        this.email = email;
    }
}
