package com.mrpd.server.domain.friends.repository;

import com.mrpd.server.domain.friends.entity.GoogleReviews;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoogleReviewsRepository extends JpaRepository<GoogleReviews, Long> {
    List<GoogleReviews> findByBenefitPartnerId(Long partnerId);
}
