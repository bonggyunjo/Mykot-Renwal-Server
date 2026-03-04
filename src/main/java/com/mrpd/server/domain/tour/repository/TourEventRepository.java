package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TourEventRepository extends JpaRepository<TourEvent, Long> {

    boolean existsByExternalId(String externalId);
    List<TourEvent> findTop100ByOrderByIdAsc();
    Page<TourEvent> findAll(Pageable pageable);
}
