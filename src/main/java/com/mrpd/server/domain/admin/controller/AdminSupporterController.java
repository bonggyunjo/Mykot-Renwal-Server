package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.service.SupporterService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 관리자 전용 서포터즈 관리 컨트롤러
 */
@RestController
@RequestMapping("/api/v1/admin/supporters")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSupporterController {

    private final SupporterService supporterService;

    /**
     * 전체 서포터즈 신청 목록 조회
     */
    @GetMapping
    public RsData<List<SupporterResponse>> getAllApplications(
            @RequestParam(required = false) Status status) {

        List<SupporterResponse> applications = supporterService.getAllApplications(status);
        return new RsData<>("200", "신청 목록 조회 성공", applications);
    }

    /**
     * 서포터즈 심사 (승인/거절)
     */
    @PatchMapping("/{id}/evaluate")
    public RsData<Void> evaluate(@PathVariable Long id, @RequestBody EvaluationRequest request) {
        supporterService.evaluate(id, request.getStatus(), request.getComment());
        return new RsData<>("200", "심사 결과가 성공적으로 반영되었습니다.");
    }

    @Getter @Setter
    public static class EvaluationRequest {
        private Status status;
        private String comment;
    }
}