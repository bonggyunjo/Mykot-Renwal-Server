package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.admin.service.AdminStatisticsService;
import com.mrpd.server.domain.user.dto.response.UserListResponse;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "관리자 - 통계", description = "관리자 전용 통계 API")
@RestController
@RequestMapping("/api/v1/admin/statistics")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final AdminStatisticsService adminStatisticsService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "전체 통계 조회", description = "유저, 전문가, 구인 구직, 베네핏 파트너의 전체 통계를 조회합니다.")
    public RsData<?> getOverallStatistics() {
        return adminStatisticsService.getOverallStatistics();
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "유저 통계 조회", description = "유저 통계를 조회합니다.")
    public RsData<?> getUserStatistics() {
        return adminStatisticsService.getUserStatistics();
    }

    @GetMapping("/experts")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "전문가 통계 조회", description = "전문가 상태별 통계 및 처리율을 조회합니다.")
    public RsData<?> getExpertStatistics() {
        return adminStatisticsService.getExpertStatistics();
    }

    @GetMapping("/job-offers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "구인 구직 통계 조회", description = "구인 구직 상태별 통계 및 처리율을 조회합니다.")
    public RsData<?> getJobOfferStatistics() {
        return adminStatisticsService.getJobOfferStatistics();
    }

    @GetMapping("/partners")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "베네핏 파트너 통계 조회", description = "베네핏 파트너 상태별 통계 및 처리율을 조회합니다.")
    public RsData<?> getPartnerStatistics() {
        return adminStatisticsService.getPartnerStatistics();
    }

    @GetMapping("/users/list")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "기간별 가입자 명단 조회",
            description = "today, month, year 중 하나를 파라미터로 받아 유저 목록을 반환합니다.")
    public RsData<List<UserListResponse>> getJoinersList(@RequestParam String period) {
        return adminStatisticsService.getJoinersByPeriod(period);
    }

    @GetMapping("/visitors")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "방문자 통계 조회", description = "일간, 월간, 연간 방문자 수를 조회합니다.")
    public RsData<?> getVisitorStatistics() {
        return adminStatisticsService.getVisitorStatistics();
    }

    @GetMapping("/visitors/list")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "방문자 목록 조회", description = "방문자 목록을 페이징하여 반환합니다.")
    public RsData<?> getVisitorList(
            @org.springdoc.core.annotations.ParameterObject
                    @org.springframework.data.web.PageableDefault(
                            sort = "visitedAt",
                            direction = org.springframework.data.domain.Sort.Direction.DESC)
                    org.springframework.data.domain.Pageable pageable) {
        return adminStatisticsService.getVisitorList(pageable);
    }
}
