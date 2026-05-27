package com.mrpd.server.domain.tour.repository;

import com.mrpd.server.domain.tour.entity.TourFood;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourFoodRepository extends JpaRepository<TourFood, Long> {
    Page<TourFood> findByMainTitleContainingOrItemcntntsContaining(
            String title, String address, Pageable pageable);
}
