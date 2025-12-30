package com.mrpd.server.domain.loginhistory.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * 로그인 이력(LoginHistory) 엔티티
 * 사용자의 로그인 시도 기록을 저장합니다.
 * 성공/실패 여부, IP 주소, 사용자 에이전트, 실패 사유 등의 정보를 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Entity
@Getter
@Setter
@Table(name="login_history")
@NoArgsConstructor
@SuperBuilder
public class LoginHistory extends BaseEntity {

    /**
     * 로그인한 사용자
     * 로그인 실패 시 null일 수 있습니다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * 클라이언트 IP 주소
     */
    @Column(name = "ip", nullable = false)
    private String ip;

    /**
     * 계정 ID (이메일 또는 사용자 ID)
     * 로그인 실패 시에도 기록됩니다.
     */
    @Column(name = "account_id", nullable = false)
    private String accountId;

    /**
     * 접속 브라우저 정보 (User-Agent)
     */
    @Column(name = "user_agent", nullable = false)
    private String userAgent;

    /**
     * 로그인 상태 (SUCCESS: 성공, FAILURE: 실패)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "login_status", nullable = false)
    private LoginStatus loginStatus;

    /**
     * 로그인 실패 이유
     * 로그인 성공 시 null입니다.
     */
    @Column(name = "fail_reason")
    private String failReason;

    /**
     * 로그인 시도 시간
     */
    @Column(name = "logged_at", nullable = false)
    private LocalDateTime loggedAt;

    /**
     * 마지막 활동 시간 (체류 시간 계산용)
     */
    @Column(name = "last_activity_at")
    private LocalDateTime lastActivityAt;

    /**
     * 총 체류 시간 (초 단위)
     */
    @Column(name = "stay_duration")
    private Long stayDuration;
}
