package com.mrpd.server.domain.user.controller;

import com.mrpd.server.domain.user.dto.request.FindAccountIdRequest;
import com.mrpd.server.domain.user.dto.request.LoginRequest;
import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.request.UserUpdateRequest;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "로그인 상태를 종료하고 토큰 쿠키를 제거합니다.")
    public RsData<?> logout(HttpServletRequest request, HttpServletResponse response) {
        return userService.logout(request, response);
    }

    @PatchMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> updateMyProfile( // 메서드 이름도 명확하게 변경
                                      @Valid @ModelAttribute UserUpdateRequest request,
                                      @CurrentUser SecurityUser user) {

        // URL에 ID가 없으니 오해의 소지가 없고, 토큰(user.getId())을 쓰는 게 자연스러움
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

}
