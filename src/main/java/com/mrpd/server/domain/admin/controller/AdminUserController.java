package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.admin.service.AdminUserService;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "관리자 - 유저 관리", description = "관리자 전용 유저 관리 API")
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public RsData<?> userList(){

        return adminUserService.getUserList();
    }

}
