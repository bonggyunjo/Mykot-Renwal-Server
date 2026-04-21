package com.mrpd.server.domain.payment.repository;

import com.mrpd.server.domain.payment.entity.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<Payment> findAllByMateIdOrderByCreatedAtDesc(Long mateId);
}
