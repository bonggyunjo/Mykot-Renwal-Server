package com.mrpd.server.domain.post.repository;

import com.mrpd.server.domain.post.entity.PostViewHistory;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostViewHistoryRepository extends JpaRepository<PostViewHistory, Long> {
    Optional<PostViewHistory> findByPostIdAndUserId(Long postId, Long userId);
}
