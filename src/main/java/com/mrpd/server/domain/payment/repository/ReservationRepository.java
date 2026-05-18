package com.mrpd.server.domain.payment.repository;

import com.mrpd.server.domain.payment.entity.Reservation;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    long countBySupporterIdAndStatus(Long supporterId, Reservation.ReservationStatus status);

    List<Reservation> findBySupporterIdOrderByCreatedAtDesc(Long supporterId);

    Optional<Reservation> findByPaymentId(Long paymentId);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.payment WHERE r.payment.id IN :paymentIds")
    List<Reservation> findAllByPaymentIdIn(@Param("paymentIds") List<Long> paymentIds);

    void deleteBySupporterId(@Param("supporterId") Long supporterId);
}
