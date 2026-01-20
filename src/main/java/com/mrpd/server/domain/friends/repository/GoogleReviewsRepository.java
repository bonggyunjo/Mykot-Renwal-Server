package com.mrpd.server.domain.friends.repository;

import com.mrpd.server.domain.friends.entity.GoogleReviews;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GoogleReviewsRepository extends JpaRepository<GoogleReviews, Long> {
    List<GoogleReviews> findByBenefitPartnerId(Long partnerId);
}