package com.mrpd.server.domain.userblock.controller;

import com.mrpd.server.domain.userblock.service.UserBlockService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "UserBlockController", description = "사용자 차단(Block) API")
@RestController
@RequestMapping("/api/v1/blocks")
@RequiredArgsConstructor
public class UserBlockController {

    private final UserBlockService userBlockService;

    @Operation(summary = "사용자 차단하기", description = "특정 사용자를 차단합니다.")
    @PostMapping("/{blockedId}")
    public ResponseEntity<RsData<String>> blockUser(
            @Parameter(hidden = true) @CurrentUser SecurityUser user,
            @PathVariable Long blockedId) {

        RsData<String> rsData = userBlockService.blockUser(user.getId(), blockedId);
        return ResponseEntity.status(201).body(rsData);
    }

    @Operation(summary = "사용자 차단 해제하기", description = "특정 사용자의 차단을 해제합니다.")
    @DeleteMapping("/{blockedId}")
    public ResponseEntity<RsData<String>> unblockUser(
            @Parameter(hidden = true) @CurrentUser SecurityUser user,
            @PathVariable Long blockedId) {

        RsData<String> rsData = userBlockService.unblockUser(user.getId(), blockedId);
        return ResponseEntity.ok(rsData);
    }

    @Operation(summary = "내가 차단한 사용자 ID 목록 조회", description = "내가 차단한 사용자의 ID 목록을 반환합니다.")
    @GetMapping("/me")
    public ResponseEntity<RsData<List<Long>>> getMyBlockedUserIds(
            @Parameter(hidden = true) @CurrentUser SecurityUser user) {

        List<Long> blockedUserIds = userBlockService.getBlockedUserIds(user.getId());
        return ResponseEntity.ok(new RsData<>("200", "조회 성공", blockedUserIds));
    }

    @Operation(summary = "내가 차단한 사용자 목록 상세 조회", description = "내가 차단한 사용자 목록을 반환합니다.")
    @GetMapping("/me/list")
    public ResponseEntity<
                    RsData<List<com.mrpd.server.domain.userblock.dto.response.UserBlockResponse>>>
            getMyBlockedUsersList(@Parameter(hidden = true) @CurrentUser SecurityUser user) {

        RsData<List<com.mrpd.server.domain.userblock.dto.response.UserBlockResponse>> response =
                userBlockService.getBlockedUsersList(user.getId());
        return ResponseEntity.ok(response);
    }
}
