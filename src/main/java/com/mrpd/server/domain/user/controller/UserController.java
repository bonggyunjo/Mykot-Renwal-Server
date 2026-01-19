package com.mrpd.server.domain.user.controller;

import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.user.dto.request.*;
import com.mrpd.server.domain.user.dto.response.UserDetailResponse;
import com.mrpd.server.domain.user.dto.response.UserStatsResponse;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 사용자(User) 관련 API를 제공하는 컨트롤러
 * 사용자 회원가입, 로그인, 로그아웃, 정보 수정, 아이디 찾기 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@Tag(name = "유저 관리 API", description = "사용자 회원가입, 로그인, 프로필 관리 및 활동 통계 API")
@Slf4j
public class UserController {

    private final UserService userService;
    private final LoginHistoryService loginHistoryService;

    @Operation(summary = "아이디 중복 확인", description = "입력받은 아이디(accountId)가 이미 사용 중인지 확인합니다.")
    @GetMapping("/check-id")
    public ResponseEntity<RsData<Boolean>> checkIdDuplicate(
            @Parameter(description = "확인할 아이디", example = "testuser123") @RequestParam String accountId) {
        boolean isAvailable = userService.isAccountIdAvailable(accountId);

        if (isAvailable) {
            return ResponseEntity.ok(new RsData<>("200", "사용 가능한 아이디입니다.", true));
        } else {
            return ResponseEntity.ok(new RsData<>("200", "이미 사용 중인 아이디입니다.", false));
        }
    }

    @Operation(summary = "닉네임 중복 확인", description = "입력받은 닉네임이 이미 사용 중인지 확인합니다.")
    @GetMapping("/check-nickname")
    public ResponseEntity<RsData<Boolean>> checkNicknameDuplicate(
            @Parameter(description = "확인할 닉네임", example = "마이콧매니아") @RequestParam String nickname) {
        boolean isAvailable = userService.isNicknameAvailable(nickname);

        if (isAvailable) {
            return ResponseEntity.ok(new RsData<>("200", "사용 가능한 닉네임입니다.", true));
        } else {
            return ResponseEntity.ok(new RsData<>("200", "이미 사용 중인 닉네임입니다.", false));
        }
    }

    @Operation(summary = "이메일 중복 확인", description = "입력받은 이메일이 이미 가입되어 있는지 확인합니다.")
    @GetMapping("/check-email")
    public ResponseEntity<RsData<Boolean>> checkEmailDuplicate(
            @Parameter(description = "확인할 이메일", example = "user@example.com") @RequestParam String email) {
        boolean isAvailable = userService.isEmailAvailable(email);

        if (isAvailable) {
            return ResponseEntity.ok(new RsData<>("200", "사용 가능한 이메일입니다.", true));
        } else {
            return ResponseEntity.ok(new RsData<>("200", "이미 가입된 이메일입니다.", false));
        }
    }

    @Operation(summary = "회원가입", description = "새로운 유저를 생성합니다. 프로필 이미지를 포함할 수 있습니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "회원가입 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터")
    })
    @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> signUp(
            @Parameter(description = "회원가입 요청 데이터 (Multipart)", required = true)
            @Valid @ModelAttribute UserCreateRequest request) {

        return userService.createUser(request, request.getProfileImage());
    }

    @Operation(summary = "로그인", description = "아이디와 비밀번호를 통해 인증을 진행하고 토큰을 발급합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "로그인 성공"),
            @ApiResponse(responseCode = "401", description = "인증 실패 (아이디 또는 비밀번호 불일치)")
    })
    @PostMapping("/login")
    public RsData<?> login(@RequestBody LoginRequest request, HttpServletRequest httpServletRequest, HttpServletResponse response){
        return userService.login(request, response, httpServletRequest);
    }

    @Operation(summary = "내 정보 조회", description = "현재 로그인한 사용자의 상세 프로필 정보를 조회합니다.")
    @GetMapping("/me")
    public RsData<UserDetailResponse> getMe(@CurrentUser SecurityUser user) {
        return userService.getUserDetail(user.getId());
    }

    @Value("${spring.security.oauth2.client.registration.kakao.client-id}")
    private String kakaoClientId;
    @Value("${custom.dev.frontUrl}")
    private String frontendUrl;

    @Operation(summary = "로그아웃", description = "로그인 상태를 종료하고 브라우저의 인증 쿠키를 제거합니다. 소셜 로그인의 경우 해당 서비스의 로그아웃 URL을 반환합니다.")
    @PostMapping("/logout")
    public RsData<?> logout(HttpServletRequest request,
                            HttpServletResponse response,
                            @AuthenticationPrincipal SecurityUser user) {

        userService.logout(request, response);

        String socialLogoutUrl = null;

        if (user != null) {
            String provider = user.getProvider();

            if ("KAKAO".equals(provider)) {
                socialLogoutUrl = "https://kauth.kakao.com/oauth/logout"
                        + "?client_id=" + kakaoClientId
                        + "&logout_redirect_uri=" + frontendUrl;

            } else if ("GOOGLE".equals(provider)) {
                socialLogoutUrl = null;
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("socialLogoutUrl", socialLogoutUrl);

        return new RsData<>("200", "로그아웃 되었습니다.", data);
    }

    @Operation(summary = "내 프로필 수정", description = "로그인한 사용자의 닉네임, 이메일, 프로필 이미지 등 정보를 수정합니다.")
    @PatchMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> updateMyProfile(
            @Parameter(description = "수정할 프로필 데이터 (Multipart)") @Valid @ModelAttribute UserUpdateRequest request,
            @CurrentUser SecurityUser user) {

        return userService.updateUser(user.getId(), request, request.getProfileImage());
    }

    @Operation(summary = "아이디 찾기", description = "이메일 인증을 통해 아이디를 찾습니다. 먼저 /api/v1/auth/request-code로 인증 코드를 받아야 합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "아이디 찾기 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터 또는 인증 코드 불일치"),
            @ApiResponse(responseCode = "404", description = "해당 이메일로 가입된 사용자를 찾을 수 없음")
    })
    @PostMapping("/find-account-id")
    public RsData<?> findAccountId(@Valid @RequestBody FindAccountIdRequest request) {
        return userService.findAccountIdByEmail(request);
    }

    @Operation(summary = "비밀번호 변경", description = "현재 비밀번호 확인 후 새로운 비밀번호로 변경합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "비밀번호 변경 성공"),
            @ApiResponse(responseCode = "400", description = "현재 비밀번호 불일치")
    })
    @PatchMapping("/password")
    public RsData<?> changePassword(@RequestBody @Valid ChangePasswordRequest request,
                                    @CurrentUser SecurityUser user) {

        return userService.updatePassword(
                user.getId(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );
    }

    @Operation(summary = "접속 유지(Heartbeat)", description = "사용자의 마지막 활동 시간을 갱신하여 세션 체류 시간을 기록합니다.")
    @PostMapping("/heartbeat")
    public ResponseEntity<Void> heartbeat(@CurrentUser SecurityUser user) {
        if (user != null) {
            loginHistoryService.updateActivityByUserId(user.getId());
        }
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "회원 탈퇴", description = "비밀번호 검증 후 현재 로그인한 사용자의 계정을 삭제(탈퇴)합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "회원 탈퇴 완료"),
            @ApiResponse(responseCode = "400", description = "비밀번호 불일치")
    })
    @DeleteMapping("/me")
    public RsData<Void> deleteUserByUser(@AuthenticationPrincipal SecurityUser securityUser,
                                         @RequestBody UserDeleteRequest request) {

        userService.deleteUserByUser(securityUser.getId(), request.getPassword());

        return new RsData<>("200", "회원 탈퇴가 완료되었습니다.");
    }

    @Operation(summary = "내 활동 통계 조회", description = "내가 작성한 글, 댓글, 좋아요 개수 등 활동 수치를 조회합니다.")
    @GetMapping("/me/stats")
    public RsData<UserStatsResponse> getMyStats(@CurrentUser SecurityUser user) {
        return userService.getUserStats(user.getId());
    }

}