package com.mrpd.server.domain.user.controller;

import com.mrpd.server.domain.loginhistory.entity.LoginStatus;
import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.user.dto.request.*;
import com.mrpd.server.domain.user.dto.response.UserDetailResponse;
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
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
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
@Tag(name = "유저 관리 API")
@Slf4j
public class UserController {

    private final UserService userService;
    private final LoginHistoryService loginHistoryService;
    private final AuthService authService;

    // 1. 아이디 중복 확인
    @GetMapping("/check-id")
    public ResponseEntity<RsData<Boolean>> checkIdDuplicate(@RequestParam String accountId) {
        boolean isAvailable = userService.isAccountIdAvailable(accountId);

        if (isAvailable) {
            return ResponseEntity.ok(new RsData<>("200", "사용 가능한 아이디입니다.", true));
        } else {
            // 실패(중복)여도 200 OK에 data=false를 주는 방식이 프론트 처리상 편할 수 있습니다.
            return ResponseEntity.ok(new RsData<>("200", "이미 사용 중인 아이디입니다.", false));
        }
    }

    // 2. 닉네임 중복 확인
    @GetMapping("/check-nickname")
    public ResponseEntity<RsData<Boolean>> checkNicknameDuplicate(@RequestParam String nickname) {
        boolean isAvailable = userService.isNicknameAvailable(nickname);

        if (isAvailable) {
            return ResponseEntity.ok(new RsData<>("200", "사용 가능한 닉네임입니다.", true));
        } else {
            return ResponseEntity.ok(new RsData<>("200", "이미 사용 중인 닉네임입니다.", false));
        }
    }

    // 3. 이메일 중복 확인
    @GetMapping("/check-email")
    public ResponseEntity<RsData<Boolean>> checkEmailDuplicate(@RequestParam String email) {
        boolean isAvailable = userService.isEmailAvailable(email);

        if (isAvailable) {
            return ResponseEntity.ok(new RsData<>("200", "사용 가능한 이메일입니다.", true));
        } else {
            return ResponseEntity.ok(new RsData<>("200", "이미 가입된 이메일입니다.", false));
        }
    }

    @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "유저 생성", description = "유저를 생성하는 로직")
    public RsData<?> signUp(
            @Parameter(description = "회원가입 요청 데이터", required = true)
            @Valid @ModelAttribute UserCreateRequest request) {

        return userService.createUser(request, request.getProfileImage());
    }


    @PostMapping("/login")
    @Operation(summary = "로그인", description = "유저 인증을 위한 로직")
    public RsData<?> login(@RequestBody LoginRequest request, HttpServletRequest httpServletRequest, HttpServletResponse response){

        return userService.login(request, response, httpServletRequest);

    }

    /**
     * 로그인된 사용자의 상세 정보를 조회합니다. (내 정보 조회)
     * 프론트엔드는 user ID를 몰라도, 쿠키(토큰)만 있으면 이 API를 호출할 수 있습니다.
     */
    @GetMapping("/me")
    @Operation(summary = "내 정보 조회", description = "현재 로그인한 사용자의 상세 정보를 조회합니다.")
    public RsData<UserDetailResponse> getMe(@CurrentUser SecurityUser user) {
        // @CurrentUser가 쿠키에서 유저 ID를 찾아줍니다.
        // UserService의 getUserDetail을 그대로 재활용합니다.
        return userService.getUserDetail(user.getId());
    }

    @Value("${spring.security.oauth2.client.registration.kakao.client-id}")
    private String kakaoClientId;
    @Value("${custom.dev.frontUrl}")
    private String frontendUrl;
    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "로그인 상태를 종료하고 토큰 쿠키를 제거합니다.")
    public RsData<?> logout(HttpServletRequest request,
                            HttpServletResponse response,
                            @AuthenticationPrincipal SecurityUser user) {

        // 1. 서비스 로그아웃 (쿠키 삭제, DB 처리 등)
        userService.logout(request, response);

        // 2. 소셜 로그아웃 URL 생성
        String socialLogoutUrl = null;

        // user가 null이 아니고(로그인 상태), Provider 정보를 가지고 있다면 확인
        if (user != null) {
            // SecurityUser에 추가한 getProvider() 메서드 사용
            String provider = user.getProvider();

            if ("KAKAO".equalsIgnoreCase(provider)) {
                // 카카오: 전용 로그아웃 URL 생성
                socialLogoutUrl = "https://kauth.kakao.com/oauth/logout"
                        + "?client_id=" + kakaoClientId
                        + "&logout_redirect_uri=" + frontendUrl;

            } else if ("GOOGLE".equals(provider)) {
                // 구글: 별도 리다이렉트 없음 (null 유지)
                socialLogoutUrl = null;
            }
        }

        // 3. 응답 반환
        Map<String, Object> data = new HashMap<>();
        data.put("socialLogoutUrl", socialLogoutUrl);

        return new RsData<>("200", "로그아웃 되었습니다.", data);
    }

    @PatchMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> updateMyProfile(
                                      @Valid @ModelAttribute UserUpdateRequest request,
                                      @CurrentUser SecurityUser user) {

        return userService.updateUser(user.getId(), request, request.getProfileImage());
    }

    /**
     * 이메일 인증을 통해 아이디를 찾습니다.
     * 먼저 /api/v1/auth/request-code로 인증 코드를 발송받은 후,
     * 이 엔드포인트에 이메일과 인증 코드를 전송하여 아이디를 찾을 수 있습니다.
     *
     * @param request 이메일과 인증 코드를 포함한 요청 데이터
     * @return 찾은 아이디 응답 데이터
     */
    @PostMapping("/find-account-id")
    @Operation(
            summary = "아이디 찾기",
            description = "이메일 인증을 통해 아이디를 찾습니다. 먼저 /api/v1/auth/request-code로 인증 코드를 발송받아야 합니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "아이디 찾기 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 데이터 또는 인증 코드 불일치"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "사용자를 찾을 수 없음"
            )
    })
    public RsData<?> findAccountId(@Valid @RequestBody FindAccountIdRequest request) {
        return userService.findAccountIdByEmail(request);
    }

    /**
     * 비밀번호 변경 API
     * 현재 비밀번호를 검증한 후, 일치하면 새 비밀번호로 변경합니다.
     */
    @PatchMapping("/password")
    @Operation(summary = "비밀번호 변경", description = "현재 비밀번호 확인 후 새 비밀번호로 변경합니다.")
    public RsData<?> changePassword(@RequestBody @Valid ChangePasswordRequest request,
                                    @CurrentUser SecurityUser user) {

        // UserService의 updatePassword 메서드 호출 (이전에 드린 코드)
        return userService.updatePassword(
                user.getId(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );
    }

    /**
     * 유저 ID를 받아 마지막 활동 시간과 체류 시간을 업데이트합니다.
     */
    @PostMapping("/heartbeat")
    public ResponseEntity<Void> heartbeat(@CurrentUser SecurityUser user) {
        if (user != null) {
            loginHistoryService.updateActivityByUserId(user.getId());
        }
        return ResponseEntity.ok().build();
    }

     /** 회원탈퇴 API
     * 비밀번호를 검증한 후, 회원 탈퇴를 진행합니다.
     */
    @DeleteMapping("/me")
    @Operation(summary = "회원 탈퇴", description = "사용자가 직접 회원 탈퇴를 진행합니다.")
    public RsData<Void> deleteUserByUser(@AuthenticationPrincipal SecurityUser securityUser,
                                         @RequestBody UserDeleteRequest request) {

        userService.deleteUserByUser(securityUser.getId(), request.getPassword());

        return new RsData<>("200", "회원 탈퇴가 완료되었습니다.");
    }

    /**
     * 내 활동 통계 조회 (작성 글 수, 댓글 수, 좋아요 수)
     */
    @Operation(summary = "내 활동 통계 조회", description = "로그인한 사용자의 작성 글, 댓글, 좋아요 개수를 반환합니다.")
    @GetMapping("/me/stats")
    public RsData<UserStatsResponse> getMyStats(@CurrentUser SecurityUser user) {
        return userService.getUserStats(user.getId());
    }

    /**
     * 사용자의 활동을 감지하여 토큰 세션을 연장합니다.
     * 리프레시 토큰의 남은 시간이 특정 시간 이하일 경우 새 쿠키를 발급합니다.
     */
    @Tag(name="토큰 세션 연장 API", description = "사용자의 활동을 감지하여 토큰 세션 연장 API")
    @Operation(summary = "세션 유효 기간 연장", description = "사용자 활동 감지 시 호출되며, 리프레시 토큰의 만료 임계치(20분 전) 도달 시 새로운 토큰 쿠키를 발급합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "세션이 확인되었으며, 필요시 쿠키가 갱신되었습니다."),
            @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다. (로그인 필요)")
    })
    @PostMapping("/extend-session")
    public ResponseEntity<RsData<Void>> extendSession(@CurrentUser SecurityUser user, HttpServletResponse response) {
        if (user != null) {
            authService.extendUserSession(user.getId(), response);

            loginHistoryService.updateActivityByUserId(user.getId());

            return ResponseEntity.ok(new RsData<>("200", "세션이 확인/연장되었습니다."));
        }
        return ResponseEntity.status(401).build();
    }

}
