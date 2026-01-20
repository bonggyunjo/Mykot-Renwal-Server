package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.admin.service.AdminJobOfferService;
import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "관리자 - 구인 구직 관리", description = "관리자 전용 구인 구직 관리 API")
@RestController
@RequestMapping("/api/v1/admin/job-offer")
@RequiredArgsConstructor
public class AdminJobOfferController {

    private final AdminJobOfferService adminJobOfferService;

    @PutMapping("/{offerId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "구인 정보 상태 변경", description = "관리자가 구인 정보의 승인 상태를 변경합니다.")
    public RsData<?> changeJobOfferStatus(
            @Parameter(description = "구인 정보 ID", required = true) @PathVariable Long offerId,
            @Parameter(
                            description = "변경할 상태 (PENDING, APPROVED, REJECTED, SUSPENDED)",
                            required = true)
                    @RequestParam
                    String status) {
        Status newStatus = Status.fromValue(status);
        return adminJobOfferService.changeJobOfferStatus(offerId, newStatus);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "구인 정보 목록 조회", description = "등록된 모든 구인 정보를 조회합니다.")
    public RsData<?> getJobOfferList() {
        return adminJobOfferService.getJobOfferList();
    }

    @GetMapping("/{offerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "구인 정보 상세 조회", description = "특정 구인 정보의 상세 내용을 조회합니다.")
    public RsData<?> getJobOfferDetail(
            @Parameter(description = "구인 정보 ID", required = true) @PathVariable Long offerId) {
        return adminJobOfferService.getJobOfferDetail(offerId);
    }

    @PutMapping("/{offerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "구인 정보 수정", description = "관리자가 구인 정보를 수정합니다.")
    public RsData<?> updateJobOffer(
            @Parameter(description = "구인 정보 ID", required = true) @PathVariable Long offerId,
            @RequestBody CreateJobOfferRequest request) {
        return adminJobOfferService.updateJobOffer(offerId, request);
    }

    @DeleteMapping("/{offerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "구인 정보 삭제", description = "관리자가 구인 정보를 삭제합니다.")
    public RsData<?> deleteJobOffer(
            @Parameter(description = "구인 정보 ID", required = true) @PathVariable Long offerId) {
        return adminJobOfferService.deleteJobOffer(offerId);
    }
}
