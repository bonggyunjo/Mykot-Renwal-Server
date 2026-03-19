package com.mrpd.server.domain.localroute.repository;

import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.localroute.entity.Route;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "routeTags"})
    List<Route> findAll();

    @EntityGraph(attributePaths = {"user", "routeTags"})
    List<Route> findByRouteTagsTheme(Route.RouteTheme theme);

    List<Route> findByUserIdOrderByIdDesc(Long userId);}
