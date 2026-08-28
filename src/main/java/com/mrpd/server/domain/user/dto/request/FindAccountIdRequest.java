package com.mrpd.server.domain.user.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

/**
 * 아이디 찾기를 위한 요청 DTO 이메일과 인증 코드를 받습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "아이디 찾기 요청")
@Getter
public class FindAccountIdRequest {

    /** 이메일 주소 */
    @Translate
    @Schema(description = "이메일 주소", example = "user@example.com", required = true)
    @Email(message = "유효한 이메일 형식이 아닙니다.")
    @NotBlank(message = "이메일은 필수입니다.")
    private String email;

    /** 인증 코드 */
    @Schema(description = "이메일로 받은 인증 코드", example = "ABC123", required = true)
    @NotBlank(message = "인증 코드는 필수입니다.")
    private String code;
}
