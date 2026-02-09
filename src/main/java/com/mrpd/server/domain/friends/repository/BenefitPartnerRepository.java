package com.mrpd.server.domain.friends.repository;

import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.friends.entity.PartnerCategory;
import com.mrpd.server.global.Status;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 혜택 파트너(BenefitPartner) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스 JPA를 통해 혜택 파트너 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface BenefitPartnerRepository extends JpaRepository<BenefitPartner, Long> {

    /**
     * 사용자 ID로 혜택 파트너 정보 목록을 조회합니다.
     *
     * @param userId 사용자 ID
     * @return 해당 사용자의 혜택 파트너 정보 목록
     */
    List<BenefitPartner> findByUserId(Long userId);

    /**
     * 상태별 혜택 파트너 수를 조회합니다.
     *
     * @param status 조회할 상태
     * @return 해당 상태의 혜택 파트너 수
     */
    long countByStatus(Status status);

    /**
     * 상태별 혜택 파트너 목록을 조회합니다.
     *
     * @param status 조회할 상태
     * @return 해당 상태의 혜택 파트너 목록
     */
    List<BenefitPartner> findAllByStatus(Status status);

    @Query("SELECT DISTINCT p FROM BenefitPartner p LEFT JOIN FETCH p.images")
    List<BenefitPartner> findAllWithImages();

    List<BenefitPartner> findByStatus(Status status);

    List<BenefitPartner> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    List<BenefitPartner> findAllByStatus(Status status, org.springframework.data.domain.Sort sort);

    @Query(
            "SELECT DISTINCT b FROM BenefitPartner b "
                    + "LEFT JOIN b.menus m "
                    + "WHERE b.status = 'APPROVED' "
                    + "AND (:category IS NULL OR b.category = :category) "
                    + "AND (:keyword IS NULL OR :keyword = '' "
                    + "  OR (:keyword = 'LOW' AND b.minPrice < 10000) "
                    + "  OR (:keyword = 'MID' AND b.minPrice >= 10000 AND b.minPrice < 30000) "
                    + "  OR (:keyword = 'HIGH' AND b.minPrice >= 30000 AND b.minPrice < 70000) "
                    + "  OR (:keyword = 'LUXURY' AND b.minPrice >= 100000) "
                    + "  OR (:keyword = 'GOOD' AND b.storeTagline LIKE '%착한가격%') "
                    + "  OR b.businessName LIKE %:keyword% "
                    + "  OR b.storeTagline LIKE %:keyword% "
                    + "  OR ( (:isVegan = true AND m.isVegan = true) OR (:isHalal = true AND m.isHalal = true) ) "
                    + ")")
    List<BenefitPartner> searchSmart(
            @Param("keyword") String keyword,
            @Param("isVegan") boolean isVegan,
            @Param("isHalal") boolean isHalal,
            @Param("category") PartnerCategory category,
            Sort sort); //

    /** 상태와 카테고리를 동시에 만족하는 파트너 목록을 조회합니다. (FriendsFoodView 등에서 특정 카테고리만 불러올 때 사용) */
    List<BenefitPartner> findAllByStatusAndCategory(Status status, PartnerCategory category);

    /** 정렬 조건(Sort)까지 포함하여 상태와 카테고리로 조회합니다. */
    List<BenefitPartner> findAllByStatusAndCategory(
            Status status, PartnerCategory category, Sort sort);

    boolean existsByExternalId(String externalId);
}
