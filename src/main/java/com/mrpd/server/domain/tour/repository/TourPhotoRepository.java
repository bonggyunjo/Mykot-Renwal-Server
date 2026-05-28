package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourPhoto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TourPhotoRepository extends JpaRepository<TourPhoto, Long> {

    boolean existsByExternalId(String externalId);

    Page<TourPhoto> findAll(Pageable pageable);

    Page<TourPhoto> findByTitleContainingOrAddr1Containing(
            String title, String addr1, Pageable pageable);

    @Query("SELECT t FROM TourPhoto t WHERE (:gugun IS NULL OR t.addr1 LIKE %:gugun%)")
    Page<TourPhoto> findPhotosByGugun(@Param("gugun") String gugun, Pageable pageable);
}
