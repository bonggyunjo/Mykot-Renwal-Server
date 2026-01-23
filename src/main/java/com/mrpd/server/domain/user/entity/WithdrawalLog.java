package com.mrpd.server.domain.user.entity;

import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class WithdrawalLog extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String accountId;
    private String userRole;

    @Enumerated(EnumType.STRING)
    private User.WithdrawalReasonType reasonType;

    @Enumerated(EnumType.STRING)
    private WithdrawalType withdrawalType;

    @Column(columnDefinition = "TEXT")
    private String detailReason;

    public enum WithdrawalType {
        USER_SELF("사용자 본인 탈퇴"),
        ADMIN_FORCED("운영자 강제 탈퇴");

        private final String description;

        WithdrawalType(String description) {
            this.description = description;
        }
    }
}
