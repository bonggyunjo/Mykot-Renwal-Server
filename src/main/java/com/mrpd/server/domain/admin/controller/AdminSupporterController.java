package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.payment.dto.SettlementListDto;
import com.mrpd.server.domain.payment.service.PaymentService;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.service.SupporterService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin - Supporter API", description = "관리자 전용 서포터즈 신청 관리 및 심사 API")
@RestController
@RequestMapping("/api/v1/admin/supporters")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSupporterController {

    private final SupporterService supporterService;
    private final PaymentService paymentService;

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

    @Operation(summary = "서포터즈 신청 심사", description = "신청서를 승인(APPROVED)하거나 반려(REJECTED)합니다.")
    @PostMapping("/{id}/evaluate")
    public RsData<Void> evaluate(@PathVariable Long id, @RequestBody EvaluationRequest request) {
        supporterService.evaluate(id, request.getStatus(), request.getComment());
        return new RsData<>("200", "심사 처리가 완료되었습니다.");
    }

    @Operation(summary = "전체 카테고리 목록 조회", description = "신청 폼에서 사용하는 전문 분야 목록을 조회합니다.")
    @GetMapping("/categories")
    public RsData<List<SupporterResponse.CategoryDto>> getCategories() {
        List<SupporterResponse.CategoryDto> categories = supporterService.getAllCategories();
        return new RsData<>("200", "카테고리 목록 조회 성공", categories);
    }

    @Getter
    @Setter
    public static class EvaluationRequest {
        private Status status;
        private String comment;
    }

    @Operation(summary = "전체 정산 내역 조회", description = "모든 메이트의 결제 및 정산 현황을 조회합니다.")
    @GetMapping("/settlements")
    public RsData<List<SettlementListDto>> getAllSettlements() {
        List<SettlementListDto> settlements = paymentService.getAllSettlementList();
        return new RsData<>("200", "전체 정산 내역 조회 성공", settlements);
    }

    @Operation(summary = "정산완료", description = "정산후 상태를 변경합니다.")
    @PostMapping("/complete/{paymentId}")
    public ResponseEntity<?> completeSettlement(@PathVariable Long paymentId) {
        paymentService.completeSettlement(paymentId);
        return ResponseEntity.ok(Map.of("message", "정산 처리가 완료되었습니다."));
    }

    @Operation(summary = "수수료 변경", description = "해당 메이트의 수수료를 변경합니다.")
    @PutMapping("/{mateId}/fee-rate")
    public ResponseEntity<Void> updateFeeRate(
            @PathVariable Long mateId,
            @RequestBody Map<String, Double> request) {

        Double newRate = request.get("feeRate");
        paymentService.updateSupporterFeeRate(mateId, newRate);
        return ResponseEntity.ok().build();
    }
}
