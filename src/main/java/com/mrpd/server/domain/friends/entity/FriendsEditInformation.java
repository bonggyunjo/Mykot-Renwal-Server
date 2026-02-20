package com.mrpd.server.domain.friends.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table(name = "friends_update_requests")
public class FriendsEditInformation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friends_id")
    private BenefitPartner benefitPartner; // 어떤 매장에 대한 요청인지

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // 누가 요청했는지

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content; // 요청 사항 내용

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private RequestStatus status = RequestStatus.PENDING; // 처리 상태 (PENDING, APPROVED, REJECTED)

    @OneToMany(mappedBy = "updateRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FriendsEditInformationImage> images = new ArrayList<>();

    public enum RequestStatus {
        PENDING,
        APPROVED,
        REJECTED
    }

    @Column(columnDefinition = "TEXT")
    private String reason;

    public void updateStatus(RequestStatus status, String reason) {
        this.status = status;
        this.reason = reason;
    }
}
