package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourPlace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TourPlaceRepository extends JpaRepository<TourPlace, Long> {
    boolean existsByContentId(String contentId);

    Page<TourPlace> findByContentTypeId(String contentTypeId, Pageable pageable);
}
