package com.mrpd.server.domain.loginhistory.repository;

import com.mrpd.server.domain.loginhistory.entity.LoginHistory;
import com.mrpd.server.domain.loginhistory.entity.LoginStatus;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** 로그인 이력(LoginHistory)에 대한 데이터베이스 접근을 처리하는 리포지토리. */
@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {

    Page<LoginHistory> findByUserId(Long userId, Pageable pageable);

    /**
     * 계정 ID로 로그인 이력을 조회합니다. 실패한 로그인 시도(user가 null인 경우)도 포함합니다.
     *
     * @param accountId 계정 ID
     * @param pageable 페이지 정보
     * @return 로그인 이력 페이지
     */
    Page<LoginHistory> findByAccountId(String accountId, Pageable pageable);

    /**
     * 특정 유저의 가장 최근 로그인 기록을 조회 (체류 시간 업데이트용)
     *
     * @param userId 유저 ID
     * @param status 로그인 상태 (SUCCESS)
     * @return 가장 최근의 로그인 이력
     */
    Optional<LoginHistory> findFirstByUserIdAndLoginStatusOrderByLoggedAtDesc(
            Long userId, LoginStatus status);

    /** 특정 유저의 총 누적 체류 시간(초)을 계산합니다. */
    @Query("SELECT SUM(lh.stayDuration) FROM LoginHistory lh WHERE lh.user.id = :userId")
    Long sumStayDurationByUserId(@Param("userId") Long userId);

    /** 특정 기간 내 로그인 성공한 중복 없는 유저 수 (DAU/MAU 계산용) */
    @Query(
            "SELECT COUNT(DISTINCT lh.user.id) FROM LoginHistory lh "
                    + "WHERE lh.loginStatus = 'SUCCESS' AND lh.loggedAt BETWEEN :start AND :end")
    long countDistinctUserByLoggedAtBetween(
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /** 전체 유저의 평균 체류 시간 계산 */
    @Query("SELECT AVG(lh.stayDuration) FROM LoginHistory lh WHERE lh.stayDuration IS NOT NULL")
    Double getAverageStayDuration();
}
