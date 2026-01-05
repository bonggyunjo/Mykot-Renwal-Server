package com.mrpd.server.domain.supporter.repository;

import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.global.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SupporterRepository extends JpaRepository<Supporter, Long> {

    /**
     * 특정 유저가 이미 신청했는지 확인
     */
    boolean existsByUserIdAndStatus(Long userId, Status status);

    /**
     * [성능 최적화] @EntityGraph를 사용하여 categories를 Join Fetch로 한 번에 가져옵니다.
     * N+1 문제를 방지하여 목록 조회 성능을 획기적으로 높입니다.
     */
    @EntityGraph(attributePaths = {"categories"})
    List<Supporter> findAllByStatusOrderByCreatedAtDesc(Status status);

    /**
     * [기능 고도화] 특정 카테고리에 속한 승인된 메이트만 필터링 조회
     * 프론트엔드에서 카테고리 탭을 클릭했을 때 사용됩니다.
     */
    @EntityGraph(attributePaths = {"categories"})
    List<Supporter> findAllByStatusAndCategories_Id(Status status, Long categoryId);

    /**
     * 전체 조회가 필요할 경우를 대비한 Fetch Join 버전
     */
    @Override
    @EntityGraph(attributePaths = {"categories"})
    List<Supporter> findAll();

    /**
     * 국가 및 이름 검색
     */
    @EntityGraph(attributePaths = {"categories"})
    @Query("SELECT s FROM Supporter s WHERE s.status = :status " +
            "AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(s.nationality) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Supporter> findApprovedMatesWithSearch(Status status, String search);
}