package com.mrpd.server.domain.payment.dto;

import lombok.*;

@Getter
@Setter
@Builder
public class ReservationDto {
    private Long id;
    private String status;
    private Long paymentId;
}
