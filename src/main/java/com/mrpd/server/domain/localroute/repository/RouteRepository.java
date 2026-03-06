package com.mrpd.server.domain.localroute.repository;

import com.mrpd.server.domain.localroute.entity.Route;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "routeTags"})
    List<Route> findAll();

    @EntityGraph(attributePaths = {"user", "routeTags"})
    List<Route> findByRouteTagsTheme(Route.RouteTheme theme);

    @Query(
            "SELECT r FROM Route r WHERE "
                    + "(:companion IS NOT NULL AND r.targetCompanion = :companion) OR "
                    + "(:priority IS NOT NULL AND r.targetPriority = :priority) OR "
                    + "(:stay IS NOT NULL AND r.targetStay = :stay) OR "
                    + "(:transportation IS NOT NULL AND ("
                    + ":transportation = com.mrpd.server.domain.localroute.entity.Route.Transportation.ALL OR "
                    + "r.transportation = :transportation"
                    + "))")
    List<Route> findRecommendedRoutes(
            @Param("companion") Route.Companion companion,
            @Param("stay") Route.TravelStay stay,
            @Param("priority") Route.TravelPriority priority,
            @Param("travelType") Route.TravelType travelType,
            @Param("transportation") Route.Transportation transportation);
}
