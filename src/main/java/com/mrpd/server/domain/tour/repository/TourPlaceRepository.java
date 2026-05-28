package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourPlace;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TourPlaceRepository extends JpaRepository<TourPlace, Long> {
    boolean existsByContentId(String contentId);

    Page<TourPlace> findByContentTypeId(String contentTypeId, Pageable pageable);

    Page<TourPlace> findByContentTypeIdAndTitleContainingOrContentTypeIdAndAddr1Containing(
            String typeId1, String title, String typeId2, String addr1, Pageable pageable);

    Page<TourPlace> findByContentTypeIdAndEventEndDateGreaterThanEqual(
            String contentTypeId, String currentDate, Pageable pageable);

    Optional<TourPlace> findByContentId(String contentId);

    @Query(
            "SELECT t FROM TourPlace t WHERE t.contentTypeId = :contentTypeId AND (:gugun IS NULL OR t.addr1 LIKE %:gugun%)")
    Page<TourPlace> findPlacesByGugun(
            @Param("contentTypeId") String contentTypeId,
            @Param("gugun") String gugun,
            Pageable pageable);
}
