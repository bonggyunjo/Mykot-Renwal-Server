package com.mrpd.server.domain.payment.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PaymentHistoryDto {
    private Long id;
    private Long mateId;
    private String mateName;
    private String mateProfile;
    private Long amount;
    private Integer hours;
    private String rateType;
    private LocalDateTime createdAt;
}
