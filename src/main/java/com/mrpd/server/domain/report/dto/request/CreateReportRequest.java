package com.mrpd.server.domain.report.dto.request;

import com.mrpd.server.domain.report.entity.ReportReason;
import com.mrpd.server.domain.report.entity.ReportTargetType;
import com.mrpd.server.global.annotation.Translate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateReportRequest {

    @NotNull
    @Schema(description = "신고 대상 종류 (POST, COMMENT, USER, CHAT)", example = "POST")
    private ReportTargetType targetType;

    @NotNull
    @Schema(description = "신고 대상 ID", example = "1")
    private Long targetId;

    @Translate
    @NotNull
    @Schema(description = "신고 사유 (SPAM, ABUSE, OBSCENE, OTHER)", example = "SPAM")
    private ReportReason reason;

    @Schema(description = "상세 사유 (선택)", example = "부적절한 홍보성 글입니다.")
    private String detail;
}
