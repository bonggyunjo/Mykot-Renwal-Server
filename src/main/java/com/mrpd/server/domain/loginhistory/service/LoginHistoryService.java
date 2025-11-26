package com.mrpd.server.domain.loginhistory.service;

import com.mrpd.server.domain.loginhistory.entity.LoginHistory;
import com.mrpd.server.domain.loginhistory.entity.LoginStatus;
import com.mrpd.server.domain.loginhistory.repository.LoginHistoryRepository;
import com.mrpd.server.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 로그인 이력 저장을 담당하는 서비스.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LoginHistoryService {

    private final LoginHistoryRepository loginHistoryRepository;

    /**
     * 로그인 성공 이력을 저장합니다.
     *
     * @param user 로그인한 사용자
     * @param ip 클라이언트 IP
     * @param userAgent 사용자 에이전트
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSuccess(User user, String ip, String userAgent) {
        saveHistory(user, user.getAccountId(), ip, userAgent, LoginStatus.SUCCESS, null);
    }

    /**
     * 로그인 실패 이력을 저장합니다.
     *
     * @param accountIdentifier 사용자 식별 값 (계정 ID 혹은 이메일)
     * @param ip 클라이언트 IP
     * @param userAgent 사용자 에이전트
     * @param failReason 실패 사유
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(String accountIdentifier, String ip, String userAgent, String failReason) {
        saveHistory(null, accountIdentifier, ip, userAgent, LoginStatus.FAILURE, failReason);
    }

    private void saveHistory(User user, String accountId, String ip, String userAgent,
                             LoginStatus status, String failReason) {
        try {
            LoginHistory history = LoginHistory.builder()
                    .user(user)
                    .accountId(accountId != null ? accountId : "unknown")
                    .ip(ip != null ? ip : "unknown")
                    .userAgent(userAgent != null ? userAgent : "unknown")
                    .loginStatus(status)
                    .failReason(failReason)
                    .loggedAt(LocalDateTime.now())
                    .build();

            loginHistoryRepository.save(history);
        } catch (Exception e) {
            log.warn("로그인 이력 저장 실패 - reason: {}", e.getMessage());
        }
    }
}

