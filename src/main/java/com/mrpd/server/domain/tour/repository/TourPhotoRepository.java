package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourPhoto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TourPhotoRepository extends JpaRepository<TourPhoto, Long> {

    boolean existsByExternalId(String externalId);
    List<TourPhoto> findTop100ByOrderByIdAsc();
    Page<TourPhoto> findAll(Pageable pageable);
}
