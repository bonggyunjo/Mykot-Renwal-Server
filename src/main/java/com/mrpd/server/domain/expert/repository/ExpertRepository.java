package com.mrpd.server.domain.expert.repository;

import com.mrpd.server.domain.expert.entity.Expert;
import com.mrpd.server.global.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 전문가(Expert) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스
 * JPA를 통해 전문가 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface ExpertRepository extends JpaRepository<Expert,Long> {

    /**
     * 사용자 ID로 전문가 정보를 조회합니다.
     *
     * @param userId 사용자 ID
     * @return 해당 사용자의 전문가 정보 Optional
     */
    Optional<Expert> findByUserId(Long userId);

    /**
     * 상태별 전문가 수를 조회합니다.
     *
     * @param status 조회할 상태
     * @return 해당 상태의 전문가 수
     */
    long countByStatus(Status status);

    /**
     * 상태별 전문가 목록을 조회합니다.
     *
     * @param status 조회할 상태
     * @return 해당 상태의 전문가 목록
     */
    List<Expert> findAllByStatus(Status status);
}
