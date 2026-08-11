package com.mrpd.server.domain.supporter.repository;

import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.GuidingDuration;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.global.Status;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface SupporterRepository extends JpaRepository<Supporter, Long> {

    /** 특정 상태의 신청자 수 카운트 */
    long countByStatus(Status status);

    /** 1:1 관계 -> 특정 유저의 서포터 등록 여부 확인 */
    boolean existsByUserId(Long userId);

    /** 유저 ID로 서포터 정보 조회 */
    @EntityGraph(attributePaths = {"user", "categories", "languages"})
    Optional<Supporter> findByUserId(Long userId);

    /** user, categories, languages를 한 번에 가져옴 (N+1 방지) */
    @EntityGraph(attributePaths = {"user", "categories", "languages"})
    @Query(
            "SELECT DISTINCT s FROM Supporter s "
                    + "LEFT JOIN FETCH s.languages "
                    + "LEFT JOIN FETCH s.categories "
                    + "WHERE s.status = :status")
    List<Supporter> findAllByStatusOrderByCreatedAtDesc(@Param("status") Status status);

    @Override
    @EntityGraph(attributePaths = {"user", "categories", "languages"})
    @Query("SELECT DISTINCT s FROM Supporter s")
    List<Supporter> findAll();

    @EntityGraph(attributePaths = {"user", "categories", "languages"})
    @Query(
            "SELECT DISTINCT s FROM Supporter s WHERE s.status = :status "
                    + "AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.introduction) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.jobTitle) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.university) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Supporter> findApprovedMatesWithSearch(
            @Param("status") Status status,
            @Param("search") String search,
            @Param("duration") GuidingDuration duration);

    @Modifying
    @Transactional
    @Query(
            value =
                    "DELETE FROM supporter_attachments WHERE supporter_id = (SELECT id FROM supporters WHERE user_id = :userId)",
            nativeQuery = true)
    void deleteAttachmentsByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query(
            value =
                    "DELETE FROM supporter_languages WHERE supporter_id = (SELECT id FROM supporters WHERE user_id = :userId)",
            nativeQuery = true)
    void deleteLanguagesByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query(
            value =
                    "DELETE FROM supporter_category_map WHERE supporter_id = (SELECT id FROM supporters WHERE user_id = :userId)",
            nativeQuery = true)
    void deleteCategoryMapsByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Supporter s WHERE s.user.id = :userId")
    void deleteByUserIdDirectly(@Param("userId") Long userId);

    @EntityGraph(attributePaths = {"user"})
    List<Supporter> findAllByUserIdIn(List<Long> userIds);

    @Query(
            "SELECT new com.mrpd.server.domain.supporter.dto.SupporterResponse$SitemapDto(s.id, s.modifiedAt) "
                    + "FROM Supporter s WHERE s.status = :status")
    List<SupporterResponse.SitemapDto> findSitemapDataByStatus(@Param("status") Status status);

    @Query("select s from Supporter s left join fetch s.attachments where s.user.id = :userId")
    Optional<Supporter> findByUserIdWithAttachments(@Param("userId") Long userId);

    boolean existsByUserIdAndStatus(Long userId, Status status);

    @EntityGraph(attributePaths = {"user", "categories", "languages"})
    @Query(
            "SELECT DISTINCT s FROM Supporter s "
                    + "LEFT JOIN FETCH s.languages "
                    + "LEFT JOIN FETCH s.categories "
                    + "WHERE s.status = :status "
                    + "AND EXISTS (SELECT r FROM Route r WHERE r.user.id = s.user.id AND r.isDraft = false) "
                    + "ORDER BY s.createdAt DESC")
    List<Supporter> findMainMatesWithRouteByStatus(@Param("status") Status status);

    @EntityGraph(attributePaths = {"user", "categories", "languages"})
    @Query(
            "SELECT DISTINCT s FROM Supporter s "
                    + "LEFT JOIN FETCH s.languages "
                    + "LEFT JOIN FETCH s.categories "
                    + "WHERE s.status = :status "
                    + "ORDER BY CASE WHEN EXISTS (SELECT r FROM Route r WHERE r.user.id = s.user.id AND r.isDraft = false) THEN 0 ELSE 1 END ASC, "
                    + "s.createdAt DESC")
    List<Supporter> findAllByStatusOrderByRouteExistAndCreatedAtDesc(
            @Param("status") Status status);

    @EntityGraph(attributePaths = {"user", "categories", "languages"})
    @Query(
            "SELECT DISTINCT s FROM Supporter s WHERE s.status = :status "
                    + "AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.introduction) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.jobTitle) LIKE LOWER(CONCAT('%', :search, '%')) "
                    + "OR LOWER(s.university) LIKE LOWER(CONCAT('%', :search, '%'))) "
                    + "ORDER BY CASE WHEN EXISTS (SELECT r FROM Route r WHERE r.user.id = s.user.id AND r.isDraft = false) THEN 0 ELSE 1 END ASC, "
                    + "s.createdAt DESC")
    List<Supporter> findApprovedMatesWithSearchOrderByRouteExist(
            @Param("status") Status status,
            @Param("search") String search,
            @Param("duration") GuidingDuration duration);
}
