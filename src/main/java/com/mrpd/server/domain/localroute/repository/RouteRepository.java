package com.mrpd.server.domain.localroute.repository;

import com.mrpd.server.domain.localroute.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {
}
