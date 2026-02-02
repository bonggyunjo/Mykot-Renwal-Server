package com.mrpd.server.domain.supporter.repository;

import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.global.Status;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SupporterRepository extends JpaRepository<Supporter, Long> {

    /** 특정 상태의 서포터즈(로컬메이트) 인원수를 카운트 */
    long countByStatus(Status status);

    /** 특정 유저가 이미 신청했는지 확인 */
    boolean existsByUserIdAndStatus(Long userId, Status status);

    /**
     * [성능 최적화] @EntityGraph를 사용하여 categories를 Join Fetch로 한 번에 가져옵니다. N+1 문제를 방지하여 목록 조회 성능을 획기적으로
     * 높입니다.
     */
    @EntityGraph(attributePaths = {"categories"})
    List<Supporter> findAllByStatusOrderByCreatedAtDesc(Status status);

    /** 전체 조회가 필요할 경우를 대비한 Fetch Join 버전 */
    @Override
    @EntityGraph(attributePaths = {"categories"})
    List<Supporter> findAll();

    /** 국가 및 이름 검색 */
    @EntityGraph(attributePaths = {"categories"})
    @Query(
            "SELECT s FROM Supporter s WHERE s.status = :status "
                    + "AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.nationality) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Supporter> findApprovedMatesWithSearch(Status status, String search);
}
