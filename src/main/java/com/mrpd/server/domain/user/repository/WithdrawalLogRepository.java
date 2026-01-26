package com.mrpd.server.domain.user.repository;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.entity.WithdrawalLog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WithdrawalLogRepository extends JpaRepository<WithdrawalLog, Long> {
    long countByReasonType(User.WithdrawalReasonType reasonType);

    List<WithdrawalLog> findTop10ByReasonTypeOrderByCreatedAtDesc(
            User.WithdrawalReasonType reasonType);

    Optional<WithdrawalLog> findFirstByUserIdOrderByCreatedAtDesc(Long userId);
}
