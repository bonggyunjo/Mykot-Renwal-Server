package com.mrpd.server.domain.supporter.controller;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.service.SupporterService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supporters")
@RequiredArgsConstructor
public class SupporterController {
    private final SupporterService supporterService;

    @PostMapping("/apply")
    public RsData<Void> apply(@CurrentUser SecurityUser user, @Valid @RequestBody SupporterRequest request) {
        supporterService.apply(user.getId(), request);

        return new RsData<>("200", "서포터즈 신청이 완료되었습니다.");
    }

    /**
     * 메인 페이지 로컬 메이트 목록 조회 (로그인 불필요)
     * status가 APPROVED인 데이터만 반환하며, 검색어가 있을 경우 필터링합니다.
     */
    @GetMapping("/mates")
    public RsData<List<SupporterResponse>> getApprovedMates(
            @RequestParam(value = "search", required = false) String search
    ) {
        List<SupporterResponse> mates = supporterService.getAllApplications(Status.APPROVED, search);
        return new RsData<>("200", "로컬 메이트 목록 조회 성공", mates);
    }

    /**
     * 등록 폼이나 필터 바에서 사용할 전체 카테고리 목록 조회
     */
    @GetMapping("/categories")
    public RsData<List<SupporterResponse.CategoryDto>> getCategories() {
        List<SupporterResponse.CategoryDto> categories = supporterService.getAllCategories();
        return new RsData<>("200", "카테고리 목록 조회 성공", categories);
    }


}