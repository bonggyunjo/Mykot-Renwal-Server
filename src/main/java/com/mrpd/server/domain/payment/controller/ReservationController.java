package com.mrpd.server.domain.payment.controller;

import com.mrpd.server.domain.payment.dto.ReservationDto;
import com.mrpd.server.domain.payment.repository.ReservationRepository;
import com.mrpd.server.domain.payment.service.PaymentService;
import com.mrpd.server.domain.payment.service.ReservationService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationRepository reservationRepository;
    private final PaymentService paymentService;
    private final ReservationService reservationService;

    @GetMapping("/count/pending/{supporterId}")
    public ResponseEntity<Long> getPendingCount(
            @Parameter(hidden = true) @CurrentUser SecurityUser user) {
        long count = reservationService.getPendingCountByUserId(user.getId());
        return ResponseEntity.ok(count);
    }

    @GetMapping("/supporter/me")
    public RsData<List<ReservationDto>> getMyReservations(@CurrentUser SecurityUser user) {
        List<ReservationDto> data = reservationService.getSupporterReservations(user.getId());
        return new RsData<>("200", "조회 성공", data);
    }

    @PostMapping("/{id}/confirm")
    public RsData<Void> confirm(@PathVariable Long id) {
        reservationService.confirmReservation(id);
        return new RsData<>("200", "예약이 수락되었습니다.");
    }
}
