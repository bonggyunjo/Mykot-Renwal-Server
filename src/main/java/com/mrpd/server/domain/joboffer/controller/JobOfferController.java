package com.mrpd.server.domain.joboffer.controller;

import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.domain.joboffer.dto.response.CreateJobOfferResponse;
import com.mrpd.server.domain.joboffer.dto.response.JobOfferDetailResponse;
import com.mrpd.server.domain.joboffer.service.JobOfferService;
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
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 구인 정보(JobOffer) 관련 API를 제공하는 컨트롤러 구인 정보의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "구인 정보", description = "구인 정보 관리 API")
@RestController
@RequestMapping("/api/v1/job-offer")
@RequiredArgsConstructor
public class JobOfferController {

    private final JobOfferService jobOfferService;

    /**
     * 새로운 구인 정보를 생성합니다.
     *
     * @param request 구인 정보 생성 요청 데이터 (회사명, 연락처, 지역, 직종, 제목 등)
     * @return 생성된 구인 정보 응답 데이터
     */
    @Operation(summary = "구인 정보 생성", description = "새로운 구인 정보를 등록합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "구인 정보 생성 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                CreateJobOfferResponse.class))),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터")
            })
    @PostMapping()
    public RsData<CreateJobOfferResponse> createJobOffer(
            @RequestBody CreateJobOfferRequest request, @CurrentUser SecurityUser user) {
        return jobOfferService.createJobOffer(request, user.getId());
    }

    /**
     * 등록된 모든 구인 정보를 조회합니다.
     *
     * @return 모든 구인 정보 리스트 응답 데이터
     */
    @Operation(summary = "구인 정보 목록 조회", description = "등록된 모든 구인 정보를 조회합니다.")
    @ApiResponse(
            responseCode = "200",
            description = "구인 정보 목록 조회 성공",
            content = @Content(schema = @Schema(implementation = JobOfferDetailResponse.class)))
    @GetMapping()
    public RsData<List<JobOfferDetailResponse>> getAll() {
        return jobOfferService.getAllJobOffer();
    }

    /**
     * 특정 구인 정보의 상세 내용을 조회합니다. 조회 시 조회수가 1 증가합니다.
     *
     * @param offerId 조회할 구인 정보의 ID
     * @return 구인 정보 상세 응답 데이터
     */
    @Operation(
            summary = "구인 정보 상세 조회",
            description = "특정 구인 정보의 상세 내용을 조회합니다. 조회 시 조회수가 자동으로 증가합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "구인 정보 조회 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                JobOfferDetailResponse.class))),
                @ApiResponse(responseCode = "404", description = "구인 정보를 찾을 수 없음")
            })
    @GetMapping("/{offerId}")
    public RsData<JobOfferDetailResponse> getDetailOfJobOffer(
            @Parameter(description = "구인 정보 ID", required = true, example = "1")
                    @PathVariable("offerId")
                    Long offerId) {
        return jobOfferService.getJobOfferDetail(offerId);
    }

    /**
     * 특정 구인 정보를 수정합니다. 작성자만 수정할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다.
     *
     * @param offerId 수정할 구인 정보의 ID
     * @param request 구인 정보 수정 요청 데이터
     * @param securityUser 현재 인증된 사용자 정보 (작성자 확인용)
     * @return 수정된 구인 정보 응답 데이터
     */
    @Operation(summary = "구인 정보 수정", description = "기존 구인 정보의 내용을 수정합니다. 작성자만 수정 가능합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "구인 정보 수정 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                JobOfferDetailResponse.class))),
                @ApiResponse(responseCode = "403", description = "작성자가 아님 (권한 없음)"),
                @ApiResponse(responseCode = "404", description = "구인 정보를 찾을 수 없음"),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터")
            })
    @PutMapping("/{offerId}")
    public RsData<JobOfferDetailResponse> updateJobOffer(
            @Parameter(description = "구인 정보 ID", required = true, example = "1")
                    @PathVariable("offerId")
                    Long offerId,
            @RequestBody CreateJobOfferRequest request,
            @CurrentUser SecurityUser securityUser) {
        return jobOfferService.updateJobOffer(offerId, request, securityUser.getId());
    }

    /**
     * 특정 구인 정보를 삭제합니다. 작성자만 삭제할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다.
     *
     * @param offerId 삭제할 구인 정보의 ID
     * @param securityUser 현재 인증된 사용자 정보 (작성자 확인용)
     * @return 삭제 성공 응답 (204 No Content)
     */
    @Operation(summary = "구인 정보 삭제", description = "특정 구인 정보를 삭제합니다. 작성자만 삭제 가능합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "204", description = "구인 정보 삭제 성공"),
                @ApiResponse(responseCode = "403", description = "작성자가 아님 (권한 없음)"),
                @ApiResponse(responseCode = "404", description = "구인 정보를 찾을 수 없음")
            })
    @DeleteMapping("/{offerId}")
    public ResponseEntity<Void> deleteJobOffer(
            @Parameter(description = "구인 정보 ID", required = true, example = "1")
                    @PathVariable("offerId")
                    Long offerId,
            @CurrentUser SecurityUser securityUser) {
        return jobOfferService.deleteJobOffer(offerId, securityUser.getId());
    }
}
