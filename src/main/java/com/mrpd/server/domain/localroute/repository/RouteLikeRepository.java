package com.mrpd.server.domain.localroute.repository;

import com.mrpd.server.domain.localroute.entity.RouteLike;
import java.util.Optional;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RouteLikeRepository extends JpaRepository<RouteLike, Long> {
    Optional<RouteLike> findByRouteIdAndUserId(Long routeId, Long userId);

    long countByRouteIdAndIsActiveTrue(Long routeId);

    boolean existsByRouteIdAndUserIdAndIsActiveTrue(Long routeId, Long userId);

    @Modifying(clearAutomatically = true)
    @Query("delete from RouteLike rl where rl.route.id = :routeId")
    void deleteByRouteId(@Param("routeId") Long routeId);

    @Modifying(clearAutomatically = true)
    @Query("update RouteLike rl set rl.user = null where rl.user.id = :userId")
    void anonymizeUserLikes(@Param("userId") Long userId);
}
