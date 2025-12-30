package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.admin.service.AdminUserService;
import com.mrpd.server.domain.user.dto.request.UpdateUserRequest;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "관리자 - 유저 관리", description = "관리자 전용 유저 관리 API")
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "유저 목록 조회", description = "등록된 모든 유저 정보를 조회합니다.")
    public RsData<?> getUserList(){
        return adminUserService.getUserList();
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "유저 상세 조회", description = "특정 유저의 상세 정보를 조회합니다.")
    public RsData<?> getUserDetail(
            @Parameter(description = "유저 ID", required = true)
            @PathVariable Long userId) {
        return adminUserService.getUserDetail(userId);
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "유저 정보 수정", description = "관리자가 유저 정보를 수정합니다.")
    public RsData<?> updateUser(
            @Parameter(description = "유저 ID", required = true)
            @PathVariable Long userId,
            @RequestBody UpdateUserRequest request) {
        return adminUserService.updateUser(userId, request);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "유저 정보 삭제", description = "관리자가 유저 정보를 삭제합니다.")
    public RsData<?> deleteUser(
            @Parameter(description = "유저 ID", required = true)
            @PathVariable Long userId) {
        return adminUserService.deleteUser(userId);
    }

    @GetMapping("/{userId}/login-history")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "유저 로그인 히스토리 조회", description = "특정 유저의 로그인 히스토리를 페이지네이션으로 조회합니다.")
    public RsData<?> getUserLoginHistory(
            @Parameter(description = "유저 ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "페이지 크기", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        return adminUserService.getUserLoginHistory(userId, page, size);
    }


}
