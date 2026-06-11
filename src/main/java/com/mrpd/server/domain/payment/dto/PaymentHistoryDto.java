package com.mrpd.server.domain.payment.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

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
    private Instant createdAt;
    private Long reservationId;
    private String reservationStatus;
}
