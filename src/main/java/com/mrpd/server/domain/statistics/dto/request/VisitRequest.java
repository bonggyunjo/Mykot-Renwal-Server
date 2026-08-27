package com.mrpd.server.domain.statistics.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class VisitRequest {
    @Schema(description = "기기 고유 식별자(UUID)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String deviceId;
}
