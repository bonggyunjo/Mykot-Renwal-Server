package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourInfoOffice;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TourInfoOfficeRepository extends JpaRepository<TourInfoOffice, Long> {
    boolean existsByUioSeq(String uioSeq);

    @Query("SELECT t FROM TourInfoOffice t WHERE (:gugun IS NULL OR t.address LIKE %:gugun%)")
    Page<TourInfoOffice> findInfoOfficesByGugun(@Param("gugun") String gugun, Pageable pageable);
}
