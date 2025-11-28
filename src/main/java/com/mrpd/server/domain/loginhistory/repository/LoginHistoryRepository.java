package com.mrpd.server.domain.loginhistory.repository;

import com.mrpd.server.domain.loginhistory.entity.LoginHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 로그인 이력(LoginHistory)에 대한 데이터베이스 접근을 처리하는 리포지토리.
 */
@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {

    Page<LoginHistory> findByUserId(Long userId, Pageable pageable);

    /**
     * 계정 ID로 로그인 이력을 조회합니다.
     * 실패한 로그인 시도(user가 null인 경우)도 포함합니다.
     *
     * @param accountId 계정 ID
     * @param pageable 페이지 정보
     * @return 로그인 이력 페이지
     */
    Page<LoginHistory> findByAccountId(String accountId, Pageable pageable);
}

