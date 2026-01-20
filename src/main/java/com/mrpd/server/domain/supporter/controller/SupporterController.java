package com.mrpd.server.domain.supporter.controller;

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
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 서포터즈(Supporter) 관련 API를 제공하는 컨트롤러 서포터즈 지원, 메이트 목록 조회 및 카테고리 관리 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "서포터즈 API", description = "서포터즈 지원 및 메이트 조회 관련 API")
@RestController
@RequestMapping("/api/v1/supporters")
@RequiredArgsConstructor
public class SupporterController {

    private final SupporterService supporterService;

    @Operation(summary = "서포터즈 지원", description = "로그인한 사용자가 서포터즈 신청 정보를 작성하여 지원합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "서포터즈 신청 성공"),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
                @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @PostMapping("/apply")
    public RsData<Void> apply(
            @CurrentUser SecurityUser user, @Valid @RequestBody SupporterRequest request) {
        supporterService.apply(user.getId(), request);
        return new RsData<>("200", "서포터즈 신청이 완료되었습니다.");
    }

    @Operation(
            summary = "로컬 메이트 목록 조회",
            description = "승인(APPROVED)된 서포터즈 목록을 조회합니다. 검색어를 통해 필터링이 가능합니다.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "목록 조회 성공")})
    @GetMapping("/mates")
    public RsData<List<SupporterResponse>> getApprovedMates(
            @Parameter(description = "검색어 (이름 또는 설명 등)", example = "서울")
                    @RequestParam(value = "search", required = false)
                    String search) {
        List<SupporterResponse> mates =
                supporterService.getAllApplications(Status.APPROVED, search);
        return new RsData<>("200", "로컬 메이트 목록 조회 성공", mates);
    }

    @Operation(summary = "전체 카테고리 목록 조회", description = "서포터즈 등록 및 필터링 시 사용하는 전체 카테고리 정보를 조회합니다.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "카테고리 조회 성공")})
    @GetMapping("/categories")
    public RsData<List<SupporterResponse.CategoryDto>> getCategories() {
        List<SupporterResponse.CategoryDto> categories = supporterService.getAllCategories();
        return new RsData<>("200", "카테고리 목록 조회 성공", categories);
    }
}
