package com.mrpd.server.domain.joboffer.repository;

import com.mrpd.server.domain.joboffer.entity.JobOffer;
import com.mrpd.server.global.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 구인 정보(JobOffer) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스
 * JPA를 통해 구인 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface JobOfferRepository extends JpaRepository<JobOffer, Long> {

    /**
     * 상태별 구인 정보 수를 조회합니다.
     *
     * @param status 조회할 상태
     * @return 해당 상태의 구인 정보 수
     */
    long countByStatus(Status status);

    /**
     * 상태별 구인 정보 목록을 조회합니다.
     *
     * @param status 조회할 상태
     * @return 해당 상태의 구인 정보 목록
     */
    List<JobOffer> findByStatus(Status status);
}
