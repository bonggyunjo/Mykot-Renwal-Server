package com.mrpd.server.domain.expert.controller;

import com.mrpd.server.domain.expert.dto.request.CreateExpertRequest;
import com.mrpd.server.domain.expert.dto.request.UpdateExpertRequest;
import com.mrpd.server.domain.expert.dto.response.CreateExpertResponse;
import com.mrpd.server.domain.expert.dto.response.ExpertDetailResponse;
import com.mrpd.server.domain.expert.service.ExpertService;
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
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 전문가(Expert) 관련 API를 제공하는 컨트롤러
 * 전문가 정보의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "전문가", description = "전문가 정보 관리 API")
@RestController
@RequestMapping("/api/v1/expert")
@RequiredArgsConstructor
public class ExpertController {

    private final ExpertService expertService;

    /**
     * 새로운 전문가 정보를 생성합니다.
     * 현재 로그인한 사용자를 전문가로 등록합니다.
     *
     * @param request 전문가 정보 생성 요청 데이터 (이름, 이메일, 전화번호, 지역, 전문분야 등)
     * @param user 현재 인증된 사용자 정보
     * @return 생성된 전문가 정보 응답 데이터
     */
    @Operation(
            summary = "전문가 정보 생성",
            description = "새로운 전문가 정보를 등록합니다. 현재 로그인한 사용자가 전문가로 등록됩니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "전문가 정보 생성 성공",
                    content = @Content(schema = @Schema(implementation = CreateExpertResponse.class))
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
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> createExpert(
            @Valid @RequestPart("request") CreateExpertRequest request,
            @RequestPart(value = "documentImages", required = false) List<MultipartFile> documentImages,
            @CurrentUser SecurityUser user) {
        request.setDocumentImages(documentImages);
        return expertService.createExpert(request, user.getId());
    }

    /**
     * 등록된 모든 전문가 정보를 조회합니다.
     *
     * @return 전문가 상세 정보 리스트
     */
    @Operation(
            summary = "전문가 목록 조회",
            description = "등록된 모든 전문가 정보를 조회합니다."
    )
    @ApiResponse(
            responseCode = "200",
            description = "전문가 목록 조회 성공",
            content = @Content(schema = @Schema(implementation = ExpertDetailResponse.class))
    )
    @GetMapping
    public RsData<?> getAllExperts() {
        return expertService.getAllExperts();
    }

    /**
     * 특정 전문가의 상세 정보를 조회합니다.
     *
     * @param expertId 조회할 전문가 ID
     * @return 전문가 상세 정보 응답 데이터
     */
    @Operation(
            summary = "전문가 상세 조회",
            description = "전문가 ID를 기준으로 상세 정보를 조회합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "전문가 정보 조회 성공",
                    content = @Content(schema = @Schema(implementation = ExpertDetailResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "전문가 정보를 찾을 수 없음"
            )
    })
    @GetMapping("/{expertId}")
    public RsData<?> getDetailOfExpert(
            @Parameter(description = "전문가 ID", required = true, example = "1")
            @PathVariable("expertId") Long expertId) {
        return expertService.getExpertDetail(expertId);
    }

    /**
     * 전문가 정보를 수정합니다.
     *
     * @param expertId 수정할 전문가 ID
     * @param request 수정 요청 DTO
     * @param user 현재 인증된 사용자 정보
     * @return 수정된 전문가 상세 정보
     */
    @Operation(
            summary = "전문가 정보 수정",
            description = "기존 전문가 정보의 내용을 수정합니다. 작성자만 수정 가능합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "전문가 정보 수정 성공",
                    content = @Content(schema = @Schema(implementation = ExpertDetailResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "작성자가 아님 (권한 없음)"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "전문가 정보를 찾을 수 없음"
            )
    })
    @PutMapping(value = "/{expertId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> updateExpert(
            @Parameter(description = "전문가 ID", required = true, example = "1")
            @PathVariable("expertId") Long expertId,
            @Valid @RequestPart("request") UpdateExpertRequest request,
            @RequestPart(value = "documentImages", required = false) List<MultipartFile> documentImages,
            @CurrentUser SecurityUser user) {
        request.setDocumentImages(documentImages);
        return expertService.updateExpert(expertId, request, user.getId());
    }
}
