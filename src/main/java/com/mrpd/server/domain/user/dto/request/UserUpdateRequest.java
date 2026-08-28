package com.mrpd.server.domain.user.dto.request;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "사용자 정보 수정 요청 데이터 (이미지 포함)")
public class UserUpdateRequest {

    @Schema(description = "수정할 이메일 주소", example = "updated_user@example.com")
    @Email(message = "유효한 이메일 주소를 입력해주세요.")
    private String email;

    @Translate
    @Schema(description = "수정할 닉네임 (2~10자, 한글/영문/숫자만 가능)", example = "마이콧조아")
    @Size(min = 2, max = 10, message = "닉네임은 2자 이상 10자 이하로 입력해주세요.")
    @Pattern(regexp = "^[가-힣a-zA-Z0-9]*$", message = "닉네임은 한글, 영문, 숫자만 포함할 수 있습니다.")
    private String nickname;

    @Schema(description = "휴대폰 번호 (010-XXXX-XXXX 형식)", example = "010-1234-5678")
    @Pattern(
            regexp = "^01(?:0|1|[6-9])-(?:\\d{3}|\\d{4})-\\d{4}$",
            message = "유효한 휴대폰 번호 형식이 아닙니다. (예: 010-1234-5678)")
    private String phone;

    @Translate
    @Schema(description = "사용자 실명 (한글/영문)", example = "홍길동")
    @Pattern(regexp = "^[가-힣a-zA-Z]*$", message = "이름은 한글과 영문만 입력 가능합니다.")
    private String name;

    @Schema(description = "변경할 선호 언어 코드 (예: ko, zh-CN, en)", example = "ko")
    private String language;

    @Schema(description = "새로운 프로필 이미지 파일 (MultipartFile)")
    private MultipartFile profileImage;

    @Schema(description = "기존 프로필 이미지 삭제 여부 플래그", example = "false")
    private Boolean isProfileDeleted;
}
