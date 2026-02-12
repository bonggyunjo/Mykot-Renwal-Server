package com.mrpd.server.domain.localroute.repository;

import com.mrpd.server.domain.localroute.entity.Route;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "routeTags"})
    List<Route> findAll();

    @EntityGraph(attributePaths = {"user", "routeTags"})
    List<Route> findByRouteTagsTheme(Route.RouteTheme theme);
}
