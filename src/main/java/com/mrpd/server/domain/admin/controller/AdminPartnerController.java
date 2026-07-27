package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.admin.service.AdminPartnerService;
import com.mrpd.server.domain.friends.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.response.FriendsEditInformationResponse;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "관리자 - 베네핏 파트너 관리", description = "관리자 전용 베네핏 파트너 관리 API")
@RestController
@RequestMapping("/api/v1/admin/partner")
@RequiredArgsConstructor
public class AdminPartnerController {

    private final AdminPartnerService adminPartnerService;

    @PutMapping("/{partnerId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "베네핏 파트너 상태 변경", description = "관리자가 베네핏 파트너의 승인 상태를 변경합니다.")
    public RsData<?> changePartnerStatus(
            @Parameter(description = "베네핏 파트너 ID", required = true) @PathVariable Long partnerId,
            @Parameter(
                            description = "변경할 상태 (PENDING, APPROVED, REJECTED, SUSPENDED)",
                            required = true)
                    @RequestParam
                    String status,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String category) {
        Status newStatus = Status.fromValue(status);
        return adminPartnerService.changePartnerStatus(partnerId, newStatus, reason, category);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "베네핏 파트너 목록 조회", description = "등록된 모든 베네핏 파트너 정보를 조회합니다.")
    public RsData<?> getPartnerList(
            @RequestParam(value = "status", required = false) Status status) {

        return adminPartnerService.getPartnerList(status);
    }

    @GetMapping("/{partnerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "베네핏 파트너 상세 조회", description = "특정 베네핏 파트너의 상세 정보를 조회합니다.")
    public RsData<?> getPartnerDetail(
            @Parameter(description = "베네핏 파트너 ID", required = true) @PathVariable Long partnerId) {
        return adminPartnerService.getPartnerDetail(partnerId);
    }

    @PutMapping("/{partnerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "베네핏 파트너 정보 수정", description = "관리자가 베네핏 파트너 정보를 수정합니다.")
    public RsData<?> updatePartner(
            @Parameter(description = "베네핏 파트너 ID", required = true) @PathVariable Long partnerId,
            @RequestPart UpdateBenefitPartnerRequest request,
            @RequestPart(value = "mainImage", required = false) MultipartFile mainImage,
            @RequestPart(value = "detailImages", required = false) List<MultipartFile> detailImages,
            @RequestPart(value = "menuImages", required = false) List<MultipartFile> menuImages) {
        return adminPartnerService.updatePartner(
                partnerId, request, mainImage, detailImages, menuImages);
    }

    @DeleteMapping("/{partnerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "베네핏 파트너 정보 삭제", description = "관리자가 베네핏 파트너 정보를 삭제합니다.")
    public RsData<?> deletePartner(
            @Parameter(description = "베네핏 파트너 ID", required = true) @PathVariable Long partnerId) {
        return adminPartnerService.deletePartner(partnerId);
    }

    @GetMapping("/edit-requests")
    @PreAuthorize("hasRole('ADMIN')")
    public RsData<List<FriendsEditInformationResponse>> getEditRequestList(
            @RequestParam(value = "status", required = false) String status) {
        return adminPartnerService.getEditRequestList(status);
    }

    @PutMapping("/edit-requests/{requestId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public RsData<Void> changeEditRequestStatus(
            @PathVariable Long requestId, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        String reason = body.get("reason");

        System.out.println("DEBUG: requestId = " + requestId);
        System.out.println("DEBUG: status = " + status);
        System.out.println("DEBUG: reason = " + reason);

        return adminPartnerService.changeEditRequestStatus(requestId, status, reason);
    }

    @Operation(summary = "매장 홍보 상태 변경", description = "관리자가 특정 매장을 커뮤니티 배너 홍보 대상으로 설정하거나 해제합니다.")
    @PatchMapping("/{partnerId}/promoted")
    @PreAuthorize("hasRole('ADMIN')")
    public RsData<Void> changePromotedStatus(
            @PathVariable Long partnerId, @RequestParam boolean isPromoted) {

        return adminPartnerService.changePromotedStatus(partnerId, isPromoted);
    }
}
