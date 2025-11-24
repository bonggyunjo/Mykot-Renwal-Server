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
            description = "새로운 베네핏 파트너 정보를 등록합니다. 현재 로그인한 사용자가 혜택 파트너를 등록합니다."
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
}
