package com.mrpd.server.domain.payment.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class SettlementListDto {
    private Long id;
    private Long mateId;
    private String buyerNickname;
    private String mateName;
    private Long totalAmount;
    private Long fee;
    private Long settlementAmount;
    private Integer hours;
    private String status;
    private String rateType;
    private LocalDateTime serviceDate;
    private String bankName;
    private String accountNumber;
}
