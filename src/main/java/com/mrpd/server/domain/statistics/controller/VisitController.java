package com.mrpd.server.domain.statistics.controller;

import com.mrpd.server.domain.statistics.entity.SiteVisit;
import com.mrpd.server.domain.statistics.repository.SiteVisitRepository;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "방문자", description = "방문자 통계 기록 API")
@RestController
@RequestMapping("/api/v1/visits")
@RequiredArgsConstructor
public class VisitController {

    private final SiteVisitRepository siteVisitRepository;

    @PostMapping
    @Operation(summary = "방문 기록", description = "기기 식별자(UUID)를 기준으로 일일 방문을 기록합니다.")
    public RsData<?> recordVisit(
            @jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody
                    com.mrpd.server.domain.statistics.dto.request.VisitRequest visitRequest,
            HttpServletRequest request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
                    com.mrpd.server.global.security.SecurityUser user) {

        String ip = getClientIp(request);
        LocalDate today = LocalDate.now();
        Long userId = (user != null) ? user.getId() : null;

        try {
            java.util.Optional<SiteVisit> existingVisit =
                    siteVisitRepository.findByDeviceIdAndVisitDate(
                            visitRequest.getDeviceId(), today);

            if (existingVisit.isPresent()) {
                SiteVisit visit = existingVisit.get();
                if (visit.getUserId() == null && userId != null) {
                    visit.updateUserId(userId);
                    siteVisitRepository.save(visit);
                }
            } else {
                SiteVisit visit =
                        SiteVisit.builder()
                                .deviceId(visitRequest.getDeviceId())
                                .ipAddress(ip)
                                .visitDate(today)
                                .userId(userId)
                                .visitedAt(java.time.LocalDateTime.now())
                                .build();
                siteVisitRepository.save(visit);
            }
        } catch (DataIntegrityViolationException e) {
            // 이미 동일 기기로 오늘 저장된 경우 예외 발생하므로 무시
        }

        return new RsData<>("200", "방문 기록 성공");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For가 여러 개일 경우 첫 번째 IP만 추출
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
