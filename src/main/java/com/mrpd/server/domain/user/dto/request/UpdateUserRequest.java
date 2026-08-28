package com.mrpd.server.domain.user.dto.request;

import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 사용자 정보 수정을 위한 요청 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "사용자 정보 수정 요청 데이터")
public class UpdateUserRequest {

    @Schema(description = "수정할 이메일 주소", example = "updated_user@example.com")
    @Email(message = "유효한 이메일 주소를 입력해주세요.")
    private String email;

    @Translate
    @Schema(description = "수정할 닉네임 (2~10자, 한글/영문/숫자만 가능)", example = "마이콧조아")
    @Size(min = 2, max = 10, message = "닉네임은 2자 이상 10자 이하로 입력해주세요.")
    @Pattern(regexp = "^[가-힣a-zA-Z0-9]*$", message = "닉네임은 한글, 영문, 숫자만 포함할 수 있습니다.")
    private String nickname;

    @Translate
    @Schema(description = "사용자 실명", example = "홍길동")
    private String name;

    @Schema(description = "휴대폰 번호 (010-XXXX-XXXX 형식)", example = "010-1234-5678")
    @Pattern(
            regexp = "^01(?:0|1|[6-9])-(?:\\d{3}|\\d{4})-\\d{4}$",
            message = "유효한 휴대폰 번호 형식이 아닙니다. (예: 010-1234-5678)")
    private String phone;

    @Schema(description = "프로필 이미지 경로 또는 파일명", example = "profile_image_01.png")
    private String profile;

    @Schema(description = "사용자 역할 (USER, ADMIN 등)", example = "USER")
    private Role role;

    @Schema(description = "사용 언어 (KOREAN, ENGLISH 등)", example = "KOREAN")
    private String language;
}
