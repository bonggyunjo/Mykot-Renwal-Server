package com.mrpd.server.domain.user.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateRequest {

    @Email(message = "유효한 이메일 주소를 입력해주세요.")
    private String email;

    @Size(min = 2, max = 10, message = "닉네임은 2자 이상 10자 이하로 입력해주세요.")
    @Pattern(regexp = "^[가-힣a-zA-Z0-9]*$", message = "닉네임은 한글, 영문, 숫자만 포함할 수 있습니다.")
    private String nickname;

    @Pattern(regexp = "^01(?:0|1|[6-9])-(?:\\d{3}|\\d{4})-\\d{4}$",
            message = "유효한 휴대폰 번호 형식이 아닙니다. (예: 010-1234-5678)")
    private String phone;

    @Pattern(regexp = "^[가-힣a-zA-Z]*$", message = "이름은 한글과 영문만 입력 가능합니다.")
    private String name;

    @Parameter(description = "변경할 선호 언어 (예: ko, zh-CN, en)")
    private String language;

    @Parameter(description = "프로필 이미지 (선택사항, 기존 이미지는 삭제됨)")
    private MultipartFile profileImage;
    // 프로필 이미지 삭제 여부 플래그
    private Boolean isProfileDeleted;
}



