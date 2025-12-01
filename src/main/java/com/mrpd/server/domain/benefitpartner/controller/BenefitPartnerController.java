package com.mrpd.server.domain.benefitpartner.controller;

import com.mrpd.server.domain.benefitpartner.dto.request.CreateBenefitPartnerRequest;
import com.mrpd.server.domain.benefitpartner.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.benefitpartner.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.benefitpartner.dto.response.CreateBenefitPartnerResponse;
import com.mrpd.server.domain.benefitpartner.service.BenefitPartnerService;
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
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 베네핏 파트너(BenefitPartner) 관련 API를 제공하는 컨트롤러
 * 베네핏 파트너 정보의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "베네핏 파트너", description = "베네핏 파트너 정보 관리 API")
@RestController
@RequestMapping("/api/v1/benefit-partner")
@RequiredArgsConstructor
public class BenefitPartnerController {

    private final BenefitPartnerService benefitPartnerService;

    /**
     * 새로운 베네핏 파트너 정보를 생성합니다.
     * 현재 로그인한 사용자가 베네핏 파트너를 등록합니다.
     *
     * @param request 베네핏 파트너 정보 생성 요청 데이터 (상호명, 대표자명, 카테고리, 주소 등)
     * @param user 현재 인증된 사용자 정보
     * @return 생성된 베네핏 파트너 정보 응답 데이터
     */
    @Operation(
            summary = "베네핏 파트너 정보 생성",
            description = "새로운 베네핏 파트너 정보를 등록합니다. 현재 로그인한 사용자가 베네핏 파트너를 등록합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "베네핏 파트너 정보 생성 성공",
                    content = @Content(schema = @Schema(implementation = CreateBenefitPartnerResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 데이터"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "사용자를 찾을 수 없음"
            )
    })
    @PostMapping
    public RsData<?> createBenefitPartner(
            @Valid @RequestBody CreateBenefitPartnerRequest request,
            @CurrentUser SecurityUser user) {
        return benefitPartnerService.createBenefitPartner(request, user.getId());
    }

    /**
     * 승인된 모든 베네핏 파트너 정보를 조회합니다.
     * Status가 APPROVED인 베네핏 파트너만 조회됩니다.
     *
     * @return 승인된 베네핏 파트너 상세 정보 리스트
     */
    @Operation(
            summary = "베네핏 파트너 목록 조회",
            description = "승인된 모든 베네핏 파트너 정보를 조회합니다. Status가 APPROVED인 베네핏 파트너만 조회됩니다."
    )
    @ApiResponse(
            responseCode = "200",
            description = "베네핏 파트너 목록 조회 성공",
            content = @Content(schema = @Schema(implementation = BenefitPartnerDetailResponse.class))
    )
    @GetMapping
    public RsData<?> getAllBenefitPartners() {
        return benefitPartnerService.getAllBenefitPartners();
    }

    /**
     * 특정 베네핏 파트너의 상세 정보를 조회합니다.
     * Status가 APPROVED인 베네핏 파트너만 조회 가능합니다.
     *
     * @param partnerId 조회할 베네핏 파트너 ID
     * @return 베네핏 파트너 상세 정보 응답 데이터
     */
    @Operation(
            summary = "베네핏 파트너 상세 조회",
            description = "베네핏 파트너 ID를 기준으로 상세 정보를 조회합니다. Status가 APPROVED인 베네핏 파트너만 조회 가능합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "베네핏 파트너 정보 조회 성공",
                    content = @Content(schema = @Schema(implementation = BenefitPartnerDetailResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "승인되지 않은 베네핏 파트너"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "베네핏 파트너 정보를 찾을 수 없음"
            )
    })
    @GetMapping("/{partnerId}")
    public RsData<?> getDetailOfBenefitPartner(
            @Parameter(description = "베네핏 파트너 ID", required = true, example = "1")
            @PathVariable("partnerId") Long partnerId) {
        return benefitPartnerService.getBenefitPartnerDetail(partnerId);
    }

    /**
     * 특정 베네핏 파트너 정보를 수정합니다.
     * 작성자만 수정할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다.
     * Status가 APPROVED인 베네핏 파트너만 수정 가능합니다.
     *
     * @param partnerId 수정할 베네핏 파트너의 ID
     * @param request 베네핏 파트너 정보 수정 요청 데이터
     * @param user 현재 인증된 사용자 정보 (작성자 확인용)
     * @return 수정된 베네핏 파트너 상세 정보 응답 데이터
     */
    @Operation(
            summary = "베네핏 파트너 정보 수정",
            description = "기존 베네핏 파트너 정보의 내용을 수정합니다. 작성자만 수정 가능하며, Status가 APPROVED인 베네핏 파트너만 수정 가능합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "베네핏 파트너 정보 수정 성공",
                    content = @Content(schema = @Schema(implementation = BenefitPartnerDetailResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "작성자가 아님 (권한 없음) 또는 승인되지 않은 베네핏 파트너"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "베네핏 파트너 정보를 찾을 수 없음"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 데이터"
            )
    })
    @PutMapping("/{partnerId}")
    public RsData<?> updateBenefitPartner(
            @Parameter(description = "베네핏 파트너 ID", required = true, example = "1")
            @PathVariable("partnerId") Long partnerId,
            @Valid @RequestBody UpdateBenefitPartnerRequest request,
            @CurrentUser SecurityUser user) {
        return benefitPartnerService.updateBenefitPartner(partnerId, request, user.getId());
    }

    /**
     * 베네핏 파트너 정보를 삭제합니다.
     *
     * @param partnerId 삭제할 베네핏 파트너 ID
     * @param user 현재 인증된 사용자 정보
     * @return 삭제 성공 응답
     */
    @Operation(
            summary = "베네핏 파트너 정보 삭제",
            description = "기존 베네핏 파트너 정보를 삭제합니다. 작성자만 삭제 가능합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "베네핏 파트너 정보 삭제 성공"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "작성자가 아님 (권한 없음)"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "베네핏 파트너 정보를 찾을 수 없음"
            )
    })
    @DeleteMapping("/{partnerId}")
    public RsData<?> deleteBenefitPartner(
            @Parameter(description = "베네핏 파트너 ID", required = true, example = "1")
            @PathVariable("partnerId") Long partnerId,
            @CurrentUser SecurityUser user) {
        return benefitPartnerService.deleteBenefitPartner(partnerId, user.getId());
    }
}
