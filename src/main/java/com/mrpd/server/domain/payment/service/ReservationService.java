package com.mrpd.server.domain.payment.service;

import com.mrpd.server.domain.payment.dto.ReservationDto;
import com.mrpd.server.domain.payment.entity.Payment;
import com.mrpd.server.domain.payment.entity.Reservation;
import com.mrpd.server.domain.payment.repository.ReservationRepository;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final PaymentService paymentService;

    @Transactional(readOnly = true)
    public List<ReservationDto> getSupporterReservations(Long userId) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        Supporter supporter = user.getSupporter();
        if (supporter == null) return Collections.emptyList();

        return reservationRepository
                .findBySupporterIdOrderByCreatedAtDesc(supporter.getId())
                .stream()
                .map(
                        r ->
                                ReservationDto.builder()
                                        .id(r.getId())
                                        .status(r.getStatus().name())
                                        .paymentId(
                                                r.getPayment() != null
                                                        ? r.getPayment().getId()
                                                        : null)
                                        .build())
                .collect(Collectors.toList());
    }

    public void confirmReservation(Long reservationId) {
        Reservation reservation =
                reservationRepository
                        .findById(reservationId)
                        .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));

        if (reservation.getStatus() != Reservation.ReservationStatus.PENDING) {
            throw new IllegalStateException("대기 중인 예약만 수락할 수 있습니다.");
        }

        reservation.setStatus(Reservation.ReservationStatus.CONFIRMED);
        Payment payment = reservation.getPayment();
        payment.setSettlementStatus(Payment.SettlementStatus.WAITING);
    }

    public void rejectReservation(Long reservationId) {
        Reservation reservation =
                reservationRepository
                        .findById(reservationId)
                        .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));

        if (reservation.getStatus() != Reservation.ReservationStatus.PENDING) {
            throw new IllegalStateException("대기 중인 예약만 거절할 수 있습니다.");
        }

        try {
            Payment payment = reservation.getPayment();
            boolean refundSuccess = false;
            if ("PAYPAL".equals(payment.getPayMethod())) {
                refundSuccess = paymentService.requestPayPalRefund(payment);
            } else {
                refundSuccess = paymentService.requestInicisRefund(payment);
            }
            if (refundSuccess) {
                reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
                log.info("환불 성공으로 인한 예약 취소 완료: {}", reservationId);
            } else {
                throw new RuntimeException(payment.getPayMethod() + " 환불 승인이 거절되었습니다.");
            }

        } catch (Exception e) {
            log.error("환불 처리 중 오류 발생: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public long getPendingCountByUserId(Long userId) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        Supporter supporter = user.getSupporter();

        if (supporter == null) {
            return 0L;
        }
        return reservationRepository.countBySupporterIdAndStatus(
                supporter.getId(), Reservation.ReservationStatus.PENDING);
    }
}
