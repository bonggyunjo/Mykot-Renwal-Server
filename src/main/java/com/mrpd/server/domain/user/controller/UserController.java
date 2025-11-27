package com.mrpd.server.domain.user.controller;

import com.mrpd.server.domain.user.dto.request.LoginRequest;
import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.request.UserUpdateRequest;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
    public RsData<?> signUP(@Valid @RequestPart("user") UserCreateRequest request,
                            @RequestPart(value = "profileImage", required = false) MultipartFile profileImage){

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
            @PathVariable Long userId,
            @Valid @RequestPart("user") UserUpdateRequest request,
            @RequestPart(value = "profileImage", required = false) MultipartFile profileImage
    ) {
        return userService.updateUser(userId, request, profileImage);
    }

}
