package com.mrpd.server.domain.supporter.repository;

import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.global.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupporterRepository extends JpaRepository<Supporter, Long> {
    /**
     특정 유저가 이미 신청했는지 확인 (중복 신청 방지용)
     */

    boolean existsByUserIdAndStatus(Long userId, Status status);

    /**
     관리자가 심사하기 위해 특정 상태(예: PENDING)의 신청서만 모아보기
     */
    List<Supporter> findAllByStatusOrderByCreatedAtDesc(Status status);
}