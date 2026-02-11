package com.mrpd.server.domain.supporter.repository;

import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.global.Status;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupporterRepository extends JpaRepository<Supporter, Long> {

    /** 특정 상태의 신청자 수 카운트 (Admin 대시보드용) */
    long countByStatus(Status status);

    /** 특정 유저의 중복 신청 확인 */
    boolean existsByUserIdAndStatus(Long userId, Status status);

    /** [성능 최적화] categories와 languages를 Join Fetch로 한 번에 가져옴. */
    @EntityGraph(attributePaths = {"categories", "languages"})
    @Query("SELECT DISTINCT s FROM Supporter s WHERE s.status = :status ORDER BY s.createdAt DESC")
    List<Supporter> findAllByStatusOrderByCreatedAtDesc(@Param("status") Status status);

    /** 전체 조회가 필요할 경우 (Admin) */
    @Override
    @EntityGraph(attributePaths = {"categories", "languages"})
    @Query("SELECT DISTINCT s FROM Supporter s")
    List<Supporter> findAll();

    /** [통합 검색] 이름, 자기소개, 직업(전문가), 대학교(대학생) 필드에서 검색 */
    @EntityGraph(attributePaths = {"categories", "languages"})
    @Query(
            "SELECT DISTINCT s FROM Supporter s WHERE s.status = :status "
                    + "AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.introduction) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.jobTitle) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.university) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Supporter> findApprovedMatesWithSearch(
            @Param("status") Status status, @Param("search") String search);
}
