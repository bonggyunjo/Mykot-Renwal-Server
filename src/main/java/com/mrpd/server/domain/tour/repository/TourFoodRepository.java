package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourFood;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TourFoodRepository extends JpaRepository<TourFood, Long> {
    Page<TourFood> findByMainTitleContainingOrItemcntntsContaining(
            String title, String address, Pageable pageable);

    @Query("SELECT t FROM TourFood t WHERE (:gugun IS NULL OR t.gunguName LIKE %:gugun%)")
    Page<TourFood> findFoodsByGugun(@Param("gugun") String gugun, Pageable pageable);
}
