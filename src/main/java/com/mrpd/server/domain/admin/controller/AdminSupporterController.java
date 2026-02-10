package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.service.SupporterService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin - Supporter API", description = "관리자 전용 서포터즈 신청 관리 및 심사 API")
@RestController
@RequestMapping("/api/v1/admin/supporters")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSupporterController {

    private final SupporterService supporterService;

    @Operation(summary = "전체 서포터즈 신청 목록 조회", description = "상태(Status)별로 신청 목록을 조회합니다.")
    @GetMapping
    public RsData<List<SupporterResponse>> getAllApplications(
            @RequestParam(required = false) Status status) {
        List<SupporterResponse> applications = supporterService.getAllApplications(status);
        return new RsData<>("200", "신청 목록 조회 성공", applications);
    }

    @Operation(summary = "서포터즈 신청 상세 조회", description = "특정 신청서의 모든 상세 정보(첨부파일 포함)를 조회합니다.")
    @GetMapping("/{id}")
    public RsData<SupporterResponse> getApplication(@PathVariable Long id) {
        SupporterResponse response = supporterService.getApplication(id);
        return new RsData<>("200", "상세 정보 조회 성공", response);
    }

    @Operation(summary = "서포터즈 심사 (승인/거절)", description = "심사 결과 반영 및 사용자의 권한을 업데이트합니다.")
    @PatchMapping("/{id}/evaluate")
    public RsData<Void> evaluate(@PathVariable Long id, @RequestBody EvaluationRequest request) {
        supporterService.evaluate(id, request.getStatus(), request.getComment());
        return new RsData<>("200", "심사 결과가 성공적으로 반영되었습니다.");
    }

    @Getter
    @Setter
    public static class EvaluationRequest {
        private Status status;
        private String comment;
    }
}