package com.mrpd.server.domain.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentResultDto {
    private String resultCode;
    private String resultMsg;
    private String tid;
    private String payMethod;
    private String TotPrice;
    private String applDate;
    private String applTime;
    private String CARD_Num;
}
