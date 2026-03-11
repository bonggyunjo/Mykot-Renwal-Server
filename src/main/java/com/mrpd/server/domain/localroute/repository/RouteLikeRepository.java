package com.mrpd.server.domain.localroute.repository;

import com.mrpd.server.domain.localroute.entity.RouteLike;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RouteLikeRepository extends JpaRepository<RouteLike, Long> {
    Optional<RouteLike> findByRouteIdAndUserId(Long routeId, Long userId);
    long countByRouteIdAndIsActiveTrue(Long routeId);
    boolean existsByRouteIdAndUserIdAndIsActiveTrue(Long routeId, Long userId);
}
