package com.mrpd.server.domain.localroute.repository;

import com.mrpd.server.domain.localroute.dto.response.RouteListResponse;
import com.mrpd.server.domain.localroute.entity.Route;
import io.lettuce.core.dynamic.annotation.Param;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    @EntityGraph(attributePaths = {"user", "routeTags"})
    List<Route> findByIsDraftFalseAndStatus(Route.RouteStatus status);

    List<Route> findByIsDraftFalse();

    @Query(
            "SELECT DISTINCT r FROM Route r "
                    + "JOIN r.routeTags t "
                    + "WHERE t.theme = :theme AND r.isDraft = false AND r.status = com.mrpd.server.domain.localroute.entity.Route.RouteStatus.APPROVED")
    List<Route> findByRouteTagsThemeAndIsDraftFalse(@Param("theme") Route.RouteTheme theme);

    List<Route> findByUserIdOrderByIdDesc(Long userId);

    List<Route> findByUserIdAndIsDraftFalseOrderByIdDesc(Long userId);

    List<Route> findAllByUserId(Long userId);

    @Query(
            "SELECT new com.mrpd.server.domain.localroute.dto.response.RouteListResponse$SitemapDto(r.id, r.modifiedAt) "
                    + "FROM Route r WHERE r.isDraft = false AND r.status = com.mrpd.server.domain.localroute.entity.Route.RouteStatus.APPROVED")
    List<RouteListResponse.SitemapDto> findSitemapData();

    long countByUserId(Long userId);

    List<Route> findByUserIdAndIsDraftOrderByIdDesc(Long userId, boolean isDraft);

    @Query("select distinct r from Route r left join fetch r.routeItems where r.user.id = :userId")
    List<Route> findAllByUserIdWithRouteItems(@Param("userId") Long userId);

    @Query(
            "select rii.imagePath from RouteItemImage rii where rii.routeItem.route.user.id = :userId")
    List<String> findImagePathsByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Route r JOIN FETCH r.routeItems ri WHERE ri.id = :routeItemId")
    Optional<Route> findByRouteItemIdWithItems(@Param("routeItemId") Long routeItemId);

    Page<Route> findByRouteTagsThemeAndIsDraftFalseAndStatus(
            Route.RouteTheme theme, Route.RouteStatus status, Pageable pageable);

    Page<Route> findByIsDraftFalseAndStatus(Route.RouteStatus status, Pageable pageable);

    boolean existsByUserIdAndIsDraftFalse(Long userId);
}
