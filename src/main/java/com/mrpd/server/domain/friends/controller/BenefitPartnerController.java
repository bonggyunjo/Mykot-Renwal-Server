package com.mrpd.server.domain.friends.controller;

import com.mrpd.server.domain.friends.dto.request.CreateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.request.FriendsEditInformationRequest;
import com.mrpd.server.domain.friends.dto.request.FriendsSearchRequest;
import com.mrpd.server.domain.friends.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.friends.dto.response.CreateBenefitPartnerResponse;
import com.mrpd.server.domain.friends.dto.response.MyFriendsResponse;
import com.mrpd.server.domain.friends.service.BenefitPartnerService;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 프랜즈 관련 API를 제공하는 컨트롤러 프랜즈 정보의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "마이콧 프랜즈", description = "프랜즈 정보 관리 API")
@RestController
@RequestMapping("/api/v1/friends")
@RequiredArgsConstructor
public class BenefitPartnerController {

    private final BenefitPartnerService benefitPartnerService;
    private final PostService postService;

    /**
     * 새로운 프랜즈 정보를 생성합니다. 현재 로그인한 사용자가 프랜즈를 등록합니다.
     *
     * @param request 프랜즈 정보 생성 요청 데이터 (상호명, 대표자명, 카테고리, 주소 등)
     * @param user 현재 인증된 사용자 정보
     * @return 생성된 프랜즈 정보 응답 데이터
     */
    @Operation(summary = "프랜즈 정보 생성", description = "새로운 프랜즈 정보를 등록합니다. 현재 로그인한 사용자가 프랜즈를 등록합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "프랜즈 정보 생성 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                CreateBenefitPartnerResponse
                                                                        .class))),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
                @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
            })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RsData<CreateBenefitPartnerResponse>> createBenefitPartner(
            @RequestPart("request") @Valid CreateBenefitPartnerRequest request,
            @RequestPart(value = "mainImage", required = false) MultipartFile mainImage,
            @RequestPart(value = "detailImages", required = false) List<MultipartFile> detailImages,
            @RequestPart(value = "menuImages", required = false) List<MultipartFile> menuImages,
            @RequestPart(value = "licenseImages", required = false)
                    List<MultipartFile> licenseImages,
            @CurrentUser SecurityUser user) {

        RsData<CreateBenefitPartnerResponse> response =
                benefitPartnerService.createBenefitPartner(
                        request, mainImage, menuImages, detailImages, licenseImages, user.getId());

        return ResponseEntity.status(201).body(response);
    }

    /** 승인된 모든 프랜즈 정보를 조회합니다. */
    @Operation(
            summary = "프랜즈 목록 조회",
            description = "승인된 모든 프랜즈 정보를 조회합니다. Status가 APPROVED인 프랜즈만 조회됩니다.")
    @ApiResponse(
            responseCode = "200",
            description = "프랜즈 목록 조회 성공",
            content =
                    @Content(schema = @Schema(implementation = BenefitPartnerDetailResponse.class)))
    @GetMapping
    public RsData<?> getAllBenefitPartners(FriendsSearchRequest request) {
        return benefitPartnerService.getSortedFriends(request);
    }

    /** 특정 프랜즈의 상세 정보를 조회합니다. */
    @Operation(
            summary = "프랜즈 상세 조회",
            description = "프랜즈 ID를 기준으로 상세 정보를 조회합니다. Status에 상관없이 모든 상태의 프랜즈를 조회할 수 있습니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "프랜즈 정보 조회 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                BenefitPartnerDetailResponse
                                                                        .class))),
                @ApiResponse(responseCode = "404", description = "프랜즈 정보를 찾을 수 없음")
            })
    @GetMapping("/{partnerId}")
    public RsData<?> getDetailOfBenefitPartner(
            @Parameter(description = "프랜즈 ID", required = true, example = "1")
                    @PathVariable("partnerId")
                    Long partnerId) {
        return benefitPartnerService.getBenefitPartnerDetail(partnerId);
    }

    /** 특정 프랜즈 정보를 수정합니다. */
    @Operation(
            summary = "프랜즈 정보 수정",
            description =
                    "기존 프랜즈 정보의 내용을 수정합니다. 작성자만 수정 가능하며, Status에 상관없이 모든 상태의 프랜즈를 수정할 수 있습니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "프랜즈 정보 수정 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                BenefitPartnerDetailResponse
                                                                        .class))),
                @ApiResponse(responseCode = "403", description = "작성자가 아님 (권한 없음)"),
                @ApiResponse(responseCode = "404", description = "프랜즈 정보를 찾을 수 없음")
            })
    @PutMapping("/{partnerId}")
    public RsData<?> updateBenefitPartner(
            @Parameter(description = "프랜즈 ID", required = true, example = "1")
                    @PathVariable("partnerId")
                    Long partnerId,
            @Valid @RequestPart("request") UpdateBenefitPartnerRequest request,
            @RequestPart(value = "mainImage", required = false) MultipartFile mainImage,
            @RequestPart(value = "detailImages", required = false) List<MultipartFile> detailImages,
            @RequestPart(value = "menuImages", required = false) List<MultipartFile> menuImages,
            @RequestPart(value = "licenseImages", required = false)
                    List<MultipartFile> licenseImages,
            @CurrentUser SecurityUser user) {
        return benefitPartnerService.updateBenefitPartner(
                partnerId,
                request,
                mainImage,
                detailImages,
                menuImages,
                licenseImages,
                user.getId());
    }

    /** 프랜즈 정보를 삭제합니다. */
    @Operation(summary = "프랜즈 정보 삭제", description = "기존 프랜즈 정보를 삭제합니다. 작성자만 삭제 가능합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "프랜즈 정보 삭제 성공"),
                @ApiResponse(responseCode = "403", description = "작성자가 아님 (권한 없음)"),
                @ApiResponse(responseCode = "404", description = "프랜즈 정보를 찾을 수 없음")
            })
    @DeleteMapping("/{partnerId}")
    public RsData<?> deleteBenefitPartner(
            @Parameter(description = "프랜즈 ID", required = true, example = "1")
                    @PathVariable("partnerId")
                    Long partnerId,
            @CurrentUser SecurityUser user) {
        return benefitPartnerService.deleteBenefitPartner(partnerId, user.getId());
    }

    /** 특정 매장에 등록된 리뷰 목록을 조회합니다. */
    @Operation(summary = "매장별 리뷰 조회", description = "특정 매장에 작성된 리뷰 목록을 가져옵니다.")
    @GetMapping("/{partnerId}/reviews")
    public RsData<List<PostSummaryResponse>> getPartnerReviews(@PathVariable Long partnerId) {
        return postService.getReviewsByPartner(partnerId);
    }

    /** 마이페이지: 현재 로그인한 사용자가 등록한 매장 목록을 조회합니다. */
    @Operation(
            summary = "내 매장 목록 조회 (마이페이지)",
            description = "현재 로그인한 사용자가 등록한 매장 목록을 조회합니다. 상태 및 반려 사유를 포함합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "내 매장 목록 조회 성공",
                        content =
                                @Content(
                                        schema = @Schema(implementation = MyFriendsResponse.class)))
            })
    @GetMapping("/my-list")
    public ResponseEntity<RsData<List<MyFriendsResponse>>> getMyStores(
            @CurrentUser SecurityUser user) {
        RsData<List<MyFriendsResponse>> response = benefitPartnerService.getMyStores(user.getId());
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "프랜즈 정보 수정 요청 제출",
            description = "일반 사용자가 매장의 틀린 정보를 수정해달라고 사진과 함께 요청을 보냅니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "수정 요청 제출 성공",
                        content = @Content(schema = @Schema(implementation = Long.class))),
                @ApiResponse(responseCode = "400", description = "이미지가 첨부되지 않았거나 잘못된 데이터"),
                @ApiResponse(responseCode = "404", description = "프랜즈 정보를 찾을 수 없음")
            })
    @PostMapping(value = "/report", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RsData<Long>> reportUpdate(
            @RequestPart("request") @Valid FriendsEditInformationRequest requestDto,
            @RequestPart("images") List<MultipartFile> images,
            @CurrentUser SecurityUser user) {

        if (images == null || images.isEmpty() || images.get(0).isEmpty()) {
            throw new BusinessLogicException(ExceptionCode.FILE_EMPTY);
        }

        Long savedId = benefitPartnerService.createUpdateRequest(requestDto, images, user.getId());

        return ResponseEntity.ok(new RsData<>("200", "정보 수정 요청이 제출되었습니다.", savedId));
    }

    @Operation(summary = "주변 프랜즈 매장 조회", description = "현재 위치 좌표를 기반으로 지정된 반경 내의 매장을 조회합니다.")
    @GetMapping("/nearby")
    public RsData<List<BenefitPartnerDetailResponse>> getNearbyFriends(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "5.0") Double radius) {
        return benefitPartnerService.getNearbyFriends(lat, lng, radius);
    }

    @Operation(
            summary = "카테고리별 추천 프랜즈 조회",
            description =
                    "메인 페이지용으로 각 카테고리(FOOD, SHOPPING, BEAUTY, STAY)별 평점이 가장 높은 매장을 1개씩 총 4개 조회합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "추천 목록 조회 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                BenefitPartnerDetailResponse
                                                                        .class)))
            })
    @GetMapping("/recommendations")
    public ResponseEntity<RsData<List<BenefitPartnerDetailResponse>>> getTopRatedPerCategory() {
        RsData<List<BenefitPartnerDetailResponse>> response =
                benefitPartnerService.getTopRatedPerCategory();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "사이트맵용 프렌즈 목록 조회")
    @GetMapping("/sitemap")
    public RsData<List<BenefitPartnerDetailResponse.SitemapDto>> getFriendsForSitemap() {
        return new RsData<>(
                "200", "프렌즈 사이트맵 데이터 조회 성공", benefitPartnerService.getSitemapFriendsList());
    }

    @Operation(summary = "관리자 매장 강제 삭제", description = "관리자가 사유를 입력하여 매장을 강제로 삭제합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "삭제 성공"),
                @ApiResponse(responseCode = "403", description = "관리자 권한 없음"),
                @ApiResponse(responseCode = "404", description = "매장 정보를 찾을 수 없음")
            })
    @DeleteMapping("/{partnerId}/admin")
    public RsData<Void> deletePartnerByAdmin(
            @Parameter(description = "삭제할 매장 ID", required = true, example = "1")
                    @PathVariable("partnerId")
                    Long partnerId,
            @RequestParam("reason") String reason,
            @CurrentUser SecurityUser user) {

        // 1. 관리자 권한 체크 (SecurityUser의 권한 확인 방식에 따라 조정 가능)
        if (user == null
                || !user.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return new RsData<>("403", "관리자 권한이 필요합니다.", null);
        }

        // 2. 서비스 호출 (앞서 구현한 서비스 메서드)
        benefitPartnerService.deleteBenefitPartnerByAdmin(partnerId, reason);

        return new RsData<>("200", "관리자에 의해 매장이 삭제되었습니다.");
    }
}
