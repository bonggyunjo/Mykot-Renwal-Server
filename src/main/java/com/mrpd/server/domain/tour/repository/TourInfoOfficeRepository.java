package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourInfoOffice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourInfoOfficeRepository extends JpaRepository<TourInfoOffice, Long> {
    boolean existsByUioSeq(String uioSeq);
}
