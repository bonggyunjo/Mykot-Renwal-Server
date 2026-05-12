package com.mrpd.server.domain.payment.entity;

import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@Table(name = "payments")
@NoArgsConstructor
@SuperBuilder
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 이니시스 거래 고유 번호 (환불/조회 시 필수) */
    @Column(nullable = false, unique = true)
    private String tid;

    @Column(nullable = false)
    private Long amount;

    private String payMethod;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.READY;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mate_id", referencedColumnName = "id")
    private Supporter mate;

    public enum PaymentStatus {
        READY,
        PAID,
        CANCELLED,
        FAILED
    }

    @Column(nullable = false)
    private Integer hours;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_status")
    private SettlementStatus settlementStatus = SettlementStatus.NOT_STARTED;

    public enum SettlementStatus {
        WAITING,
        COMPLETED,
        NOT_STARTED
    }

    @Column(name = "people_count", nullable = false)
    @Builder.Default
    private Integer peopleCount = 1;
}
