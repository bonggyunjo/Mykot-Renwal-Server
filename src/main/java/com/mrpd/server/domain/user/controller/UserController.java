package com.mrpd.server.domain.user.controller;

import com.mrpd.server.domain.user.dto.request.LoginRequest;
import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.request.UserUpdateRequest;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// 대충 유저 정보를 변경하는 컨트롤러
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@Tag(name = "유저 관리 API")
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "유저 생성", description = "유저를 생성하는 로직")
    public RsData<?> signUP(
            @Parameter(description = "아이디", required = true)
            @RequestParam("accountId") @NotBlank(message = "아이디는 필수 입력 값입니다.") @Size(min = 5, message = "아이디는 5자 이상으로 입력해주세요.") @Pattern(regexp = "^(?=.*[a-z])(?=.*\\d)[a-z0-9]+$", message = "아이디는 영소문자와 숫자를 조합해 입력해주세요.") String accountId,
            @Parameter(description = "비밀번호", required = true)
            @RequestParam("password") @NotBlank(message = "비밀번호는 필수 입력 값입니다.") @Size(min = 8, max = 20, message = "비밀번호는 8자 이상 20자 이하로 입력해주세요.") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&])[A-Za-z0-9@$!%*?&]{8,20}$", message = "비밀번호는 8-20자이며 영문 소/대문자, 숫자, 특수문자를 각각 최소 1개 포함해야 합니다.") String password,
            @Parameter(description = "이메일", required = true)
            @RequestParam("email") @NotBlank(message = "이메일은 필수 입력 값입니다.") @Email(message = "유효한 이메일 주소를 입력해주세요.") String email,
            @Parameter(description = "닉네임")
            @RequestParam(value = "nickname", required = false) @Size(min = 2, max = 10, message = "닉네임은 2자 이상 10자 이하로 입력해주세요.") @Pattern(regexp = "^[가-힣a-zA-Z0-9]*$", message = "닉네임은 한글, 영문, 숫자만 포함할 수 있습니다.") String nickname,
            @Parameter(description = "이름", required = true)
            @RequestParam("name") @NotBlank(message = "이름은 필수 입력 값입니다.") @Pattern(regexp = "^[가-힣a-zA-Z]*$", message = "이름은 한글과 영문만 입력 가능합니다.") String name,
            @Parameter(description = "전화번호", required = true)
            @RequestParam("phone") @NotBlank(message = "전화번호는 필수 입력 값입니다.") @Pattern(regexp = "^01(?:0|1|[6-9])-(?:\\d{3}|\\d{4})-\\d{4}$", message = "유효한 휴대폰 번호 형식이 아닙니다. (예: 010-1234-5678)") String phone,
            @Parameter(description = "프로필 이미지 (선택사항)")
            @RequestPart(value = "profileImage", required = false) MultipartFile profileImage) {

        UserCreateRequest request = UserCreateRequest.builder()
                .accountId(accountId)
                .password(password)
                .email(email)
                .nickname(nickname)
                .name(name)
                .phone(phone)
                .build();

        return userService.createUser(request, profileImage);
    }


    @PostMapping("/login")
    @Operation(summary = "로그인", description = "유저 인증을 위한 로직")
    public RsData<?> login(@RequestBody LoginRequest request, HttpServletRequest httpServletRequest, HttpServletResponse response){

        return userService.login(request, response, httpServletRequest);

    }

    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "로그인 상태를 종료하고 토큰 쿠키를 제거합니다.")
    public RsData<?> logout(HttpServletRequest request, HttpServletResponse response) {
        return userService.logout(request, response);
    }

    @PatchMapping(value = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "회원정보 수정", description = "사용자 정보를 수정합니다.")
    public RsData<?> updateUser(
            @Parameter(description = "사용자 ID", required = true, example = "1")
            @PathVariable Long userId,
            @Parameter(description = "이메일")
            @RequestPart(value = "email", required = false) @Email(message = "유효한 이메일 주소를 입력해주세요.") String email,
            @Parameter(description = "닉네임")
            @RequestPart(value = "nickname", required = false) @Size(min = 2, max = 10, message = "닉네임은 2자 이상 10자 이하로 입력해주세요.") @Pattern(regexp = "^[가-힣a-zA-Z0-9]*$", message = "닉네임은 한글, 영문, 숫자만 포함할 수 있습니다.") String nickname,
            @Parameter(description = "전화번호")
            @RequestPart(value = "phone", required = false) @Pattern(regexp = "^01(?:0|1|[6-9])-(?:\\d{3}|\\d{4})-\\d{4}$", message = "유효한 휴대폰 번호 형식이 아닙니다. (예: 010-1234-5678)") String phone,
            @Parameter(description = "이름")
            @RequestPart(value = "name", required = false) @Pattern(regexp = "^[가-힣a-zA-Z]*$", message = "이름은 한글과 영문만 입력 가능합니다.") String name,
            @Parameter(description = "프로필 이미지 (선택사항, 기존 이미지는 삭제됨)")
            @RequestPart(value = "profileImage", required = false) MultipartFile profileImage
    ) {
        UserUpdateRequest request = UserUpdateRequest.builder()
                .email(email)
                .nickname(nickname)
                .phone(phone)
                .name(name)
                .build();

        return userService.updateUser(userId, request, profileImage);
    }

}
