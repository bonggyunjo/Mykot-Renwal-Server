package com.mrpd.server.domain.user.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Translate
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "회원가입 요청 데이터")
public class UserCreateRequest {

    @NotBlank(message = "아이디는 필수 입력 값입니다.")
    @Size(min = 5, message = "아이디는 5자 이상으로 입력해주세요.")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*\\d)[a-z0-9]+$", message = "아이디는 영소문자와 숫자를 조합해 입력해주세요.")
    private String accountId;

    @NotBlank(message = "비밀번호는 필수 입력 값입니다.")
    @Size(min = 8, max = 20, message = "비밀번호는 8자 이상 20자 이하로 입력해주세요.")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&])[A-Za-z0-9@$!%*?&]{8,20}$",
            message = "비밀번호는 8-20자이며 영문 소/대문자, 숫자, 특수문자를 각각 최소 1개 포함해야 합니다.")
    private String password;

    @Email(message = "유효한 이메일 주소를 입력해주세요.")
    @NotBlank(message = "이메일은 필수 입력 값입니다.")
    private String email;

    @Size(min = 2, max = 10, message = "닉네임은 2자 이상 10자 이하로 입력해주세요.")
    @Pattern(regexp = "^[\\p{L}\\p{N}]{2,10}$", message = "닉네임은 2~10자의 문자와 숫자만 가능합니다.")
    private String nickname;

    @NotBlank(message = "이름은 필수 입력 값입니다.")
    @Pattern(regexp =  "^[\\p{L}\\p{M} ]{2,20}$", message = "이름은 2~20자의 문자만 가능합니다")
    private String name;

    @NotBlank(message = "전화번호는 필수 입력 값입니다.")
    @Pattern(
            regexp = "^[0-9\\-+\\s()]{7,20}$",
            message = "유효한 전화번호 형식이 아닙니다.")
    private String phone;

    @Parameter(description = "프로필 이미지 (선택사항)")
    private MultipartFile profileImage;

    @Parameter(description = "선호 언어 (예: ko, zh, en)")
    private String language;
}
