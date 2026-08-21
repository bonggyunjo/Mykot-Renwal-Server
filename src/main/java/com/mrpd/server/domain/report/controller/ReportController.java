package com.mrpd.server.domain.report.controller;

import com.mrpd.server.domain.report.dto.request.CreateReportRequest;
import com.mrpd.server.domain.report.service.ReportService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "ReportController", description = "신고(Report) 관리 API")
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @Operation(summary = "신고하기", description = "게시글, 댓글, 사용자, 채팅 등을 신고합니다. 5회 누적 시 자동 숨김 처리됩니다.")
    @PostMapping
    public ResponseEntity<RsData<String>> createReport(
            @Parameter(hidden = true) @CurrentUser SecurityUser user,
            @Valid @RequestBody CreateReportRequest request) {

        RsData<String> rsData = reportService.createReport(user.getId(), request);
        return ResponseEntity.status(201).body(rsData);
    }
}
