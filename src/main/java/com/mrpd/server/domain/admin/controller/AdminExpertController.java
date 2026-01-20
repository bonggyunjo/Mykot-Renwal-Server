package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.admin.service.AdminExpertService;
import com.mrpd.server.domain.expert.dto.request.CreateExpertRequest;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "관리자 - 전문가 관리", description = "관리자 전용 전문가 관리 API")
@RestController
@RequestMapping("/api/v1/admin/expert")
@RequiredArgsConstructor
public class AdminExpertController {

    private final AdminExpertService adminExpertService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "전문가 목록 조회", description = "등록된 모든 전문가를 조회합니다.")
    public RsData<?> getExpertList() {
        return adminExpertService.getExpertList();
    }

    @GetMapping("/{expertId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "전문가 상세 조회", description = "특정 전문가의 상세 정보를 조회합니다.")
    public RsData<?> getExpertDetail(
            @Parameter(description = "전문가 ID", required = true) @PathVariable Long expertId) {
        return adminExpertService.getExpertDetail(expertId);
    }

    @PutMapping("/{expertId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "전문가 상태 변경", description = "관리자가 전문가의 승인 상태를 변경합니다.")
    public RsData<?> changeExpertStatus(
            @Parameter(description = "전문가 ID", required = true) @PathVariable Long expertId,
            @Parameter(
                            description = "변경할 상태 (PENDING, APPROVED, REJECTED, SUSPENDED)",
                            required = true)
                    @RequestParam
                    String status) {
        Status newStatus = Status.fromValue(status);
        return adminExpertService.changeExpertStatus(expertId, newStatus);
    }

    @PutMapping("/{expertId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "전문가 정보 수정", description = "관리자가 전문가 정보를 수정합니다.")
    public RsData<?> updateExpert(
            @Parameter(description = "전문가 ID", required = true) @PathVariable Long expertId,
            @RequestBody CreateExpertRequest request) {
        return adminExpertService.updateExpert(expertId, request);
    }

    @DeleteMapping("/{expertId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "전문가 정보 삭제", description = "관리자가 전문가 정보를 삭제합니다.")
    public RsData<?> deleteExpert(
            @Parameter(description = "전문가 ID", required = true) @PathVariable Long expertId) {
        return adminExpertService.deleteExpert(expertId);
    }
}
