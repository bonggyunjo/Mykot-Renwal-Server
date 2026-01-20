package com.mrpd.server.domain.loginhistory.service;

import com.mrpd.server.domain.loginhistory.dto.LoginHistoryPageResponse;
import com.mrpd.server.domain.loginhistory.dto.LoginHistoryResponse;
import com.mrpd.server.domain.loginhistory.entity.LoginHistory;
import com.mrpd.server.domain.loginhistory.entity.LoginStatus;
import com.mrpd.server.domain.loginhistory.mapper.LoginHistoryMapper;
import com.mrpd.server.domain.loginhistory.repository.LoginHistoryRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.rsdata.RsData;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 로그인 이력 저장을 담당하는 서비스. */
@Service
@RequiredArgsConstructor
@Slf4j
public class LoginHistoryService {

    private final LoginHistoryRepository loginHistoryRepository;
    private final LoginHistoryMapper loginHistoryMapper;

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
    public void recordFailure(
            String accountIdentifier, String ip, String userAgent, String failReason) {
        saveHistory(null, accountIdentifier, ip, userAgent, LoginStatus.FAILURE, failReason);
    }

    private void saveHistory(
            User user,
            String accountId,
            String ip,
            String userAgent,
            LoginStatus status,
            String failReason) {
        try {
            LoginHistory history =
                    LoginHistory.builder()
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

    /**
     * 로그인 이력 목록을 페이지 형태로 조회합니다.
     *
     * @param userId 사용자 ID (null이면 전체)
     * @param page 조회할 페이지 (1부터 시작)
     * @param size 페이지 크기
     * @return 로그인 이력 페이지
     */
    public RsData<LoginHistoryPageResponse> getLoginHistories(Long userId, int page, int size) {
        Pageable pageable =
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "loggedAt"));

        Page<LoginHistory> historyPage;
        if (userId != null) {
            historyPage = loginHistoryRepository.findByUserId(userId, pageable);
        } else {
            historyPage = loginHistoryRepository.findAll(pageable);
        }

        LoginHistoryPageResponse response = loginHistoryMapper.toPageResponse(historyPage);

        return new RsData<>("200", "로그인 이력을 조회했습니다.", response);
    }

    /**
     * 계정 ID로 로그인 이력을 페이지 형태로 조회합니다. 실패한 로그인 시도(user가 null인 경우)도 포함합니다.
     *
     * @param accountId 계정 ID
     * @param page 조회할 페이지 (1부터 시작)
     * @param size 페이지 크기
     * @return 로그인 이력 페이지
     */
    public RsData<LoginHistoryPageResponse> getLoginHistoriesByAccountId(
            String accountId, int page, int size) {
        Pageable pageable =
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "loggedAt"));

        Page<LoginHistory> historyPage =
                loginHistoryRepository.findByAccountId(accountId, pageable);

        LoginHistoryPageResponse response = loginHistoryMapper.toPageResponse(historyPage);

        return new RsData<>("200", "로그인 이력을 조회했습니다.", response);
    }

    /**
     * 전체 로그인 이력을 최신순으로 조회합니다.
     *
     * @return 로그인 이력 전체 목록
     */
    public RsData<List<LoginHistoryResponse>> getAllLoginHistories() {
        List<LoginHistory> sortedHistories =
                loginHistoryRepository.findAll().stream()
                        .sorted(Comparator.comparing(LoginHistory::getLoggedAt).reversed())
                        .toList();

        List<LoginHistoryResponse> histories = loginHistoryMapper.toResponseList(sortedHistories);

        return new RsData<>("200", "전체 로그인 이력을 조회했습니다.", histories);
    }

    /** 유저 ID를 받아 마지막 활동 시간과 체류 시간을 업데이트합니다. */
    @Transactional
    public void updateActivityByUserId(Long userId) {
        loginHistoryRepository
                .findFirstByUserIdAndLoginStatusOrderByLoggedAtDesc(userId, LoginStatus.SUCCESS)
                .ifPresent(
                        history -> {
                            LocalDateTime now = LocalDateTime.now();
                            history.setLastActivityAt(now);

                            if (history.getLoggedAt() != null) {
                                long seconds =
                                        java.time.Duration.between(history.getLoggedAt(), now)
                                                .getSeconds();
                                history.setStayDuration(seconds);
                            }
                        });
    }
}
