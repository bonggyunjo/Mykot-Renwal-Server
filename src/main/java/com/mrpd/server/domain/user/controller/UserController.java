package com.mrpd.server.domain.user.controller;

import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.user.dto.request.*;
import com.mrpd.server.domain.user.dto.response.UserDetailResponse;
import com.mrpd.server.domain.user.dto.response.UserPublicProfileResponse;
import com.mrpd.server.domain.user.dto.response.UserStatsResponse;
import com.mrpd.server.domain.user.service.AuthService;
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
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** 사용자(User) 관련 API를 제공하는 컨트롤러 사용자 회원가입, 로그인, 로그아웃, 정보 수정, 아이디 찾기 기능을 처리합니다. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@Tag(name = "유저 관리 API", description = "회원가입, 로그인, 내 정보 관리 등 유저 관련 서비스를 제공합니다.")
@Slf4j
public class UserController {

    private final UserService userService;
    private final LoginHistoryService loginHistoryService;
    private final AuthService authService;

    @GetMapping("/check-id")
    @Operation(summary = "아이디 중복 확인", description = "입력한 아이디가 이미 존재하는지 확인합니다. 사용 가능하면 true를 반환합니다.")
    public ResponseEntity<RsData<Boolean>> checkIdDuplicate(
            @Parameter(description = "체크할 계정 아이디", example = "user123") @RequestParam
                    String accountId) {
        boolean isAvailable = userService.isAccountIdAvailable(accountId);
        String msg = isAvailable ? "사용 가능한 아이디입니다." : "이미 사용 중인 아이디입니다.";
        return ResponseEntity.ok(new RsData<>("200", msg, isAvailable));
    }

    @GetMapping("/check-nickname")
    @Operation(summary = "닉네임 중복 확인", description = "입력한 닉네임이 이미 존재하는지 확인합니다. 사용 가능하면 true를 반환합니다.")
    public ResponseEntity<RsData<Boolean>> checkNicknameDuplicate(
            @Parameter(description = "체크할 닉네임", example = "개발왕") @RequestParam String nickname) {
        boolean isAvailable = userService.isNicknameAvailable(nickname);
        String msg = isAvailable ? "사용 가능한 닉네임입니다." : "이미 사용 중인 닉네임입니다.";
        return ResponseEntity.ok(new RsData<>("200", msg, isAvailable));
    }

    @GetMapping("/check-email")
    @Operation(
            summary = "이메일 중복 확인",
            description = "입력한 이메일로 가입된 계정이 있는지 확인합니다. 사용 가능하면 true를 반환합니다.")
    public ResponseEntity<RsData<Boolean>> checkEmailDuplicate(
            @Parameter(description = "체크할 이메일", example = "test@example.com") @RequestParam
                    String email) {
        boolean isAvailable = userService.isEmailAvailable(email);
        String msg = isAvailable ? "사용 가능한 이메일입니다." : "이미 가입된 이메일입니다.";
        return ResponseEntity.ok(new RsData<>("200", msg, isAvailable));
    }

    @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "회원가입", description = "새로운 유저를 생성합니다. 프로필 이미지는 선택 사항입니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "회원가입 성공"),
        @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패")
    })
    public RsData<?> signUp(
            @Parameter(description = "회원가입 요청 정보 및 이미지") @Valid @ModelAttribute
                    UserCreateRequest request) {
        return userService.createUser(request, request.getProfileImage());
    }

    @PostMapping("/login")
    @Operation(summary = "로그인", description = "아이디와 비밀번호를 통해 인증을 수행하고 플랫폼별 토큰을 발급합니다.") // 설명 살짝 수정
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "로그인 성공"),
        @ApiResponse(responseCode = "401", description = "아이디 또는 비밀번호 불일치")
    })
    public RsData<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpServletRequest,
            HttpServletResponse response,
            @RequestHeader(value = "X-Client-Platform", required = false, defaultValue = "web")
                    String platform) {

        return userService.login(request, response, httpServletRequest);
    }

    @GetMapping("/me")
    @Operation(summary = "내 정보 조회", description = "현재 로그인한 사용자의 상세 정보를 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    public RsData<UserDetailResponse> getMe(
            @Parameter(hidden = true) @CurrentUser SecurityUser user) {
        log.info("\n\nuserId : " + user.getId() + "\n");
        return userService.getUserDetail(user.getId());
    }

    @Value("${spring.security.oauth2.client.registration.kakao.client-id}")
    private String kakaoClientId;

    @Value("${custom.dev.frontUrl}")
    private String frontendUrl;

    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "로그인 상태를 종료하고 인증 토큰 쿠키를 제거합니다.")
    public RsData<?> logout(
            HttpServletRequest request,
            HttpServletResponse response,
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser user) {

        userService.logout(request, response);

        String socialLogoutUrl = null;
        if (user != null) {
            String provider = user.getProvider();
            if ("KAKAO".equalsIgnoreCase(provider)) {
                socialLogoutUrl =
                        "https://kauth.kakao.com/oauth/logout"
                                + "?client_id="
                                + kakaoClientId
                                + "&logout_redirect_uri="
                                + frontendUrl;
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("socialLogoutUrl", socialLogoutUrl);

        return new RsData<>("200", "로그아웃 되었습니다.", data);
    }

    @PatchMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "내 프로필 수정", description = "현재 로그인한 사용자의 닉네임, 프로필 이미지 등 정보를 수정합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "수정 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 입력값")
    })
    public RsData<?> updateMyProfile(
            @Parameter(description = "수정할 프로필 데이터") @Valid @ModelAttribute
                    UserUpdateRequest request,
            @Parameter(hidden = true) @CurrentUser SecurityUser user) {
        return userService.updateUser(user.getId(), request, request.getProfileImage());
    }

    @PostMapping("/find-account-id")
    @Operation(
            summary = "아이디 찾기",
            description = "이메일 인증을 통해 가입된 아이디를 찾습니다. 사전에 이메일 인증 코드가 발송되어야 합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "아이디 찾기 성공"),
        @ApiResponse(responseCode = "400", description = "인증 코드 불일치"),
        @ApiResponse(responseCode = "404", description = "해당 이메일의 사용자 없음")
    })
    public RsData<?> findAccountId(@Valid @RequestBody FindAccountIdRequest request) {
        return userService.findAccountIdByEmail(request);
    }

    @PatchMapping("/password")
    @Operation(summary = "비밀번호 변경", description = "기존 비밀번호 확인 후 새로운 비밀번호로 변경합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "비밀번호 변경 성공"),
        @ApiResponse(responseCode = "400", description = "현재 비밀번호 불일치")
    })
    public RsData<?> changePassword(
            @RequestBody @Valid ChangePasswordRequest request,
            @Parameter(hidden = true) @CurrentUser SecurityUser user) {
        return userService.updatePassword(
                user.getId(), request.getCurrentPassword(), request.getNewPassword());
    }

    @PostMapping("/heartbeat")
    @Operation(summary = "활동 신호(Heartbeat)", description = "사용자의 마지막 활동 시간을 업데이트하여 세션 유지를 돕습니다.")
    public ResponseEntity<Void> heartbeat(
            @Parameter(hidden = true) @CurrentUser SecurityUser user) {
        if (user != null) {
            loginHistoryService.updateActivityByUserId(user.getId());
        }
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me")
    @Operation(summary = "회원 탈퇴", description = "비밀번호 검증 후 현재 로그인한 사용자의 계정을 삭제합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "탈퇴 처리 완료"),
        @ApiResponse(responseCode = "400", description = "비밀번호 불일치")
    })
    public RsData<Void> deleteUserByUser(
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser securityUser,
            @RequestBody UserWithdrawRequest request) {
        userService.deleteUserByUser(securityUser.getId(), request);
        return new RsData<>("200", "회원 탈퇴가 완료되었습니다.");
    }

    @GetMapping("/me/stats")
    @Operation(summary = "내 활동 통계 조회", description = "내가 작성한 게시글, 댓글, 좋아요의 총 개수를 조회합니다.")
    public RsData<UserStatsResponse> getMyStats(
            @Parameter(hidden = true) @CurrentUser SecurityUser user) {
        return userService.getUserStats(user.getId());
    }

    @GetMapping("/{id}/profile")
    @Operation(summary = "타인 공개 프로필 조회", description = "채팅방 등에서 타인의 닉네임과 프로필 이미지를 조회합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
    })
    public ResponseEntity<RsData<UserPublicProfileResponse>> getUserPublicProfile(
            @Parameter(description = "조회할 유저의 PK (ID)", example = "4") @PathVariable("id")
                    Long id) {

        RsData<UserPublicProfileResponse> rsData = userService.getUserPublicProfile(id);
        return ResponseEntity.ok(rsData);
    }

    @PostMapping("/refresh")
    @Operation(summary = "토큰 재발급", description = "Refresh Token을 이용해 새로운 Access Token을 발급받습니다.")
    public RsData<String> refresh(
            @RequestHeader(value = "Refresh-Token") String refreshToken,
            @RequestHeader(value = "X-Client-Platform", required = false, defaultValue = "web")
                    String platform) {

        return authService.refreshAccessToken(platform, refreshToken);
    }
}
