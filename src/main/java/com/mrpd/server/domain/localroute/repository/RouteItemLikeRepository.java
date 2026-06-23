package com.mrpd.server.domain.localroute.repository;

import com.mrpd.server.domain.localroute.entity.RouteItemLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RouteItemLikeRepository extends JpaRepository<RouteItemLike, Long> {
    Optional<RouteItemLike> findByRouteItemIdAndUserId(Long routeItemId, Long userId);

    long countByRouteItemIdAndIsActiveTrue(Long routeItemId);

    boolean existsByRouteItemIdAndUserIdAndIsActiveTrue(Long routeItemId, Long userId);

    @Modifying(clearAutomatically = true)
    @Query("update RouteItemLike ril set ril.user = null where ril.user.id = :userId")
    void anonymizeUserLikes(@Param("userId") Long userId);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM RouteItemLike ril WHERE ril.routeItem.route.id = :routeId")
    void deleteByRouteId(@Param("routeId") Long routeId);
}
