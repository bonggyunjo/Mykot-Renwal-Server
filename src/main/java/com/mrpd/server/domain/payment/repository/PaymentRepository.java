package com.mrpd.server.domain.payment.repository;

import com.mrpd.server.domain.payment.entity.Payment;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    @Query(
            "SELECT p FROM Payment p "
                    + "JOIN FETCH p.buyer "
                    + "JOIN FETCH p.mate "
                    + "ORDER BY p.createdAt DESC")
    List<Payment> findAllWithDetails();

    @Query(
            "SELECT p FROM Payment p "
                    + "JOIN FETCH p.buyer "
                    + "WHERE p.mate.id = :mateId "
                    + "ORDER BY p.createdAt DESC")
    List<Payment> findByMateIdWithBuyer(@Param("mateId") Long mateId);

    List<Payment> findByMateIdAndSettlementStatus(Long mateId, Payment.SettlementStatus status);

    @Query(
            "SELECT p FROM Payment p JOIN FETCH p.buyer WHERE p.mate.id = :mateId AND p.createdAt BETWEEN :start AND :end")
    List<Payment> findByMateIdAndCreatedAtBetweenWithBuyer(
            @Param("mateId") Long mateId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
