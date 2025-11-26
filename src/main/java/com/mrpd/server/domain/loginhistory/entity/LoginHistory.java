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

@Entity
@Getter
@Setter
@Table(name="login_history")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class LoginHistory extends BaseEntity {


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // 아이피
    @Column(name = "ip",nullable = false)
    private String ip;

    // 이메일
    @Column(name = "account_id",nullable = false)
    private String accountId;

    // 접속 브라우저
    @Column(name = "user_agent",nullable = false)
    private String userAgent;

    // 로그인 상태
    @Enumerated(EnumType.STRING)
    @Column(name = "login_status",nullable = false)
    private LoginStatus loginStatus;

    // 실패 이유
    @Column(name = "fail_reason")
    private String failReason;

    // 로그인한 시간
    @Column(name = "logged_at",nullable = false)
    private LocalDateTime loggedAt;


}
