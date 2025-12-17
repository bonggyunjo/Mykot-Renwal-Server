package com.mrpd.server.domain.user.dto.request;

import com.mrpd.server.domain.user.entity.Role;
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
public class UpdateUserRequest {

    /** 이메일 주소 */
    @Email(message = "유효한 이메일 주소를 입력해주세요.")
    private String email;

    /** 닉네임 */
    @Size(min = 2, max = 10, message = "닉네임은 2자 이상 10자 이하로 입력해주세요.")
    @Pattern(regexp = "^[가-힣a-zA-Z0-9]*$",
            message = "닉네임은 한글, 영문, 숫자만 포함할 수 있습니다.")
    private String nickname;

    /** 이름 */
    private String name;

    /** 전화번호 */
    @Pattern(regexp = "^01(?:0|1|[6-9])-(?:\\d{3}|\\d{4})-\\d{4}$",
            message = "유효한 휴대폰 번호 형식이 아닙니다. (예: 010-1234-5678)")
    private String phone;

    /** 프로필 이미지 경로 */
    private String profile;

    /** 사용자 역할 */
    private Role role;

    /** 언어 */
    private String language;
}

