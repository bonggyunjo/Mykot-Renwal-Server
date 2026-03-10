package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourPhoto;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourPhotoRepository extends JpaRepository<TourPhoto, Long> {

    boolean existsByExternalId(String externalId);

    Page<TourPhoto> findAll(Pageable pageable);

    Page<TourPhoto> findByTitleContaining(String title, Pageable pageable);
}
