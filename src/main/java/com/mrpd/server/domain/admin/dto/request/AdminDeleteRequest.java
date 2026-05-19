package com.mrpd.server.domain.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AdminDeleteRequest {
    
    @NotBlank(message = "삭제 사유를 반드시 입력해야 합니다.")
    @Size(max = 500, message = "삭제 사유는 500자 이내로 입력해주세요.")
    private String reason;
}