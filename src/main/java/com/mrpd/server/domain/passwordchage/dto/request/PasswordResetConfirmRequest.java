package com.mrpd.server.domain.passwordchage.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Translate
@Getter
@NoArgsConstructor
@Schema(description = "비밀번호 재설정 확인 요청 데이터")
public class PasswordResetConfirmRequest {

    @Schema(
            description = "비밀번호 재설정 인증 토큰 (이메일로 발송된 토큰 값)",
            example = "a1b2c3d4-e5f6-7g8h-9i0j-k1l2m3n4o5p6")
    @NotBlank(message = "토큰은 필수 입력 값입니다.")
    private String token;

    @Schema(description = "새로운 비밀번호 (8~20자, 영문 대/소문자, 숫자, 특수문자 필수 포함)", example = "NewPassword123!")
    @NotBlank(message = "비밀번호는 필수 입력 값입니다.")
    @Size(min = 8, max = 20, message = "비밀번호는 8자 이상 20자 이하로 입력해주세요.")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&])[A-Za-z0-9@$!%*?&]{8,20}$",
            message = "비밀번호는 8-20자이며 영문 소/대문자, 숫자, 특수문자를 각각 최소 1개 포함해야 합니다.")
    private String newPassword;

    public PasswordResetConfirmRequest(String token, String newPassword) {
        this.token = token;
        this.newPassword = newPassword;
    }
}
