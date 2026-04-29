package com.mrpd.server.domain.payment.service;

import com.mrpd.server.domain.payment.dto.ReservationDto;
import com.mrpd.server.domain.payment.entity.Reservation;
import com.mrpd.server.domain.payment.repository.ReservationRepository;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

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
