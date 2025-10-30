package com.mrpd.server.domain.joboffer.repository;

import com.mrpd.server.domain.joboffer.entity.JobOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobOfferRepository extends JpaRepository<JobOffer, Long> {
}
