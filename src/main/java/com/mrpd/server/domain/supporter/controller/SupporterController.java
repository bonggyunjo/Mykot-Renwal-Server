package com.mrpd.server.domain.supporter.controller;

import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.service.SupporterService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "서포터즈 API", description = "서포터즈 지원 및 메이트 조회 관련 API")
@RestController
@RequestMapping("/api/v1/supporters")
@RequiredArgsConstructor
@Slf4j
public class SupporterController {

    private final SupporterService supporterService;
    private final PostService postService;

    @Operation(
            summary = "서포터즈 및 전문가 파트너 지원",
            description = "파트너 신청 정보(JSON)와 프로필 이미지, 증빙 서류들을 함께 업로드합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "신청 성공"),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
                @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @PostMapping(value = "/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<Void> apply(
            @CurrentUser SecurityUser user,
            @RequestPart("request") @Valid SupporterRequest request,
            @RequestPart(value = "profileImage", required = false) MultipartFile profileImage,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

        supporterService.apply(user.getId(), request, profileImage, attachments);

        return new RsData<>("200", "파트너 등록 신청이 완료되었습니다.");
    }

    @Operation(
            summary = "로컬 메이트 목록 조회",
            description = "승인(APPROVED)된 서포터즈 목록을 조회합니다. 가이드 기간 필터를 추가로 사용할 수 있습니다.")
    @GetMapping("/mates")
    public RsData<List<SupporterResponse>> getApprovedMates(
            @Parameter(description = "검색어 (이름, 학교, 직업 등)", example = "서울")
                    @RequestParam(value = "search", required = false)
                    String search,
            @CurrentUser SecurityUser user,
            @Parameter(
                            description =
                                    "가이드 가능 기간 (TWO_THREE_DAYS, FOUR_FIVE_DAYS, SIX_DAYS_PLUS)",
                            example = "TWO_THREE_DAYS")
                    @RequestParam(value = "duration", required = false)
                    String duration) {
        Long currentUserId = (user != null) ? user.getId() : null;
        List<SupporterResponse> mates =
                supporterService.getAllApplications(
                        Status.APPROVED, search, duration, currentUserId);

        return new RsData<>("200", "로컬 메이트 목록 조회 성공", mates);
    }

    @Operation(summary = "전체 카테고리 목록 조회", description = "신청 폼에서 사용하는 전문 분야 목록을 조회합니다.")
    @GetMapping("/categories")
    public RsData<List<SupporterResponse.CategoryDto>> getCategories() {
        List<SupporterResponse.CategoryDto> categories = supporterService.getAllCategories();

        return new RsData<>("200", "카테고리 목록 조회 성공", categories);
    }

    @Operation(summary = "로컬 메이트 상세 조회", description = "특정 메이트의 상세 프로필을 조회합니다.")
    @GetMapping("/{id}")
    public RsData<SupporterResponse> getMateDetail(
            @PathVariable Long id, @CurrentUser SecurityUser user) {
        Long currentUserId = (user != null) ? user.getId() : null;
        SupporterResponse response = supporterService.getApprovedMateDetail(id, currentUserId);
        return new RsData<>("200", "메이트 상세 정보 조회 성공", response);
    }

    @Operation(summary = "내 로컬메이트 정보 조회", description = "로그인한 사용자가 신청한 로컬메이트 상세 정보를 조회합니다.")
    @GetMapping("/my")
    public RsData<SupporterResponse> getMyApplication(@CurrentUser SecurityUser user) {
        SupporterResponse response = supporterService.getMyApplication(user.getId());
        return new RsData<>("200", "내 파트너 정보 조회 성공", response);
    }

    @Operation(
            summary = "내 로컬메이트 정보 수정",
            description = "등록된 내 정보를 수정합니다. 수정 시 관리자 재심사(PENDING) 상태로 변경될 수 있습니다.")
    @PatchMapping(value = "/my", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<Void> updateMyApplication(
            @CurrentUser SecurityUser user,
            @RequestPart("request") @Valid SupporterRequest request,
            @RequestPart(value = "profileImage", required = false) MultipartFile profileImage,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

        supporterService.update(user.getId(), request, profileImage, attachments);

        return new RsData<>("200", "파트너 정보 수정이 완료되었습니다.");
    }

    @Operation(summary = "메이트별 리뷰 조회", description = "특정 로컬메이트에 작성된 리뷰 목록을 가져옵니다.")
    @GetMapping("/{mateId}/reviews")
    public RsData<List<PostSummaryResponse>> getReviewsByMate(@PathVariable Long mateId) {
        return postService.getReviewsByMate(mateId);
    }

    @Operation(summary = "자격증 목록 조회", description = "자격증 목록을 조회합니다.")
    @GetMapping("/master-licenses")
    public ResponseEntity<List<SupporterResponse.LicenseMasterDto>> getMasterLicenses(
            @RequestParam String type) {
        List<SupporterResponse.LicenseMasterDto> response =
                supporterService.getLicenseMasterList(type);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "국가기술자격증 간편인증 요청", description = "자격증 조회를 위해 간편인증 푸시를 발송합니다.")
    @PostMapping("/license/auth-request")
    public RsData<Object> requestLicenseAuth(
            @RequestBody SupporterService.CertAuthRequest request) {
        Object response = supporterService.requestCertAuth(request);
        return new RsData<>("200", "인증 요청이 완료되었습니다.", response);
    }

    @Operation(summary = "국가기술자격증 최종 조회", description = "인증 완료 후 실제 자격증 목록을 가져옵니다.")
    @PostMapping("/license/auth-confirm")
    public RsData<List<Map<String, Object>>> confirmLicenseAuth(
            @RequestBody SupporterService.CertFinalRequest request) {
        List<Map<String, Object>> licenses = supporterService.confirmCertAuth(request);
        return new RsData<>("200", "자격증 조회가 성공했습니다.", licenses);
    }

    @Operation(summary = "서포터 정보 삭제", description = "관리자 권한을 가졌거나 본인인 경우 서포터 정보를 삭제할 수 있습니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "삭제 성공"),
                @ApiResponse(responseCode = "403", description = "삭제 권한 없음"),
                @ApiResponse(responseCode = "404", description = "서포터 정보를 찾을 수 없음")
            })
    @DeleteMapping("/{id}")
    public RsData<Void> deleteSupporter(
            @PathVariable Long id, @CurrentUser SecurityUser securityUser) {

        return supporterService.deleteSupporter(id, securityUser.getId());
    }

    @GetMapping("/sitemap")
    public RsData<List<SupporterResponse.SitemapDto>> getMatesForSitemap() {
        List<SupporterResponse.SitemapDto> sitemapData = supporterService.getSitemapMateList();
        return new RsData<>("200", "사이트맵 데이터 조회 성공", sitemapData);
    }

    @Operation(summary = "관리자 서포터 정보 강제 삭제", description = "관리자가 삭제 사유를 입력하여 서포터 정보를 강제로 삭제합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "삭제 성공"),
                @ApiResponse(responseCode = "403", description = "권한 없음"),
                @ApiResponse(responseCode = "404", description = "서포터 정보를 찾을 수 없음")
            })
    @DeleteMapping("/{id}/admin")
    public RsData<Void> deleteSupporterByAdmin(
            @PathVariable Long id,
            @RequestParam("reason") String reason,
            @CurrentUser SecurityUser user) {

        if (user == null
                || !user.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return new RsData<>("403", "관리자 권한이 필요합니다.", null);
        }

        supporterService.deleteSupporterByAdmin(id, reason);

        return new RsData<>("200", "관리자에 의해 서포터 정보가 삭제되었습니다.");
    }

    @Operation(summary = "관리자 서포터 정보 일시정지", description = "관리자가 일시정지 사유를 입력하여 여행친구를 일시정지 처리합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "일시정지 성공"),
                @ApiResponse(responseCode = "403", description = "권한 없음"),
                @ApiResponse(responseCode = "404", description = "서포터 정보를 찾을 수 없음")
            })
    @PatchMapping("/{id}/suspend")
    public RsData<Void> suspendSupporterByAdmin(
            @PathVariable Long id,
            @RequestParam("reason") String reason,
            @CurrentUser SecurityUser user) {

        if (user == null
                || !user.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return new RsData<>("403", "관리자 권한이 필요합니다.", null);
        }

        supporterService.suspendSupporterByAdmin(id, reason);

        return new RsData<>("200", "관리자에 의해 여행친구가 일시정지되었습니다.");
    }

    @Operation(
            summary = "여행친구 목록 조회",
            description = "승인(APPROVED)된 여행친구 목록을 메인화면에서 조회합니다.")
    @GetMapping("/main")
    public ResponseEntity<RsData<List<SupporterResponse>>> getMainMates(
            @CurrentUser SecurityUser userDetails) {

        Long userId = (userDetails != null) ? userDetails.getId() : null;
        List<SupporterResponse> responses = supporterService.getMainMatesWithRoute(userId);

        return ResponseEntity.ok(
                new RsData<>("200", "메인화면 메이트 목록 조회가 완료되었습니다.", responses)
        );
    }
}
