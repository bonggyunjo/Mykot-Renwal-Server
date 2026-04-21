package com.mrpd.server.domain.payment.repository;

import com.mrpd.server.domain.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<Payment> findAllByMateIdOrderByCreatedAtDesc(Long mateId);
}
