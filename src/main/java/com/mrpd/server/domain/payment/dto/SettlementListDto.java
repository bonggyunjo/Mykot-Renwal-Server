package com.mrpd.server.domain.payment.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SettlementListDto {
    private Long id;
    private Long mateId;
    private String buyerNickname;
    private String mateName;
    private Long totalAmount;
    private Long fee;
    private Long taxAmount;
    private Long settlementAmount;
    private Integer hours;
    private String status;
    private String rateType;
    private LocalDateTime serviceDate;
    private String bankName;
    private String accountNumber;
    private Long reservationId;
    private String reservationStatus;
    private Double feeRate;
    private Long serviceRate;
    private String bankCode;
    private Integer peopleCount;
}
