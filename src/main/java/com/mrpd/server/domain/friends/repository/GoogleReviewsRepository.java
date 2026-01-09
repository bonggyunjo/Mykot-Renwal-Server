package com.mrpd.server.domain.friends.repository;

import com.mrpd.server.domain.friends.entity.GoogleReviews;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GoogleReviewsRepository extends JpaRepository<GoogleReviews, Long> {
    // 📌 매장 ID(benefitPartner.id)로 검색하는 메서드
    List<GoogleReviews> findByBenefitPartnerId(Long partnerId);
}