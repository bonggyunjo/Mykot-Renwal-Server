package com.mrpd.server.domain.search.repository;

import com.mrpd.server.domain.search.entity.IntegratedSearch;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IntegratedSearchRepository extends JpaRepository<IntegratedSearch, Long> {

    @Query(
            value =
                    "SELECT * FROM integrated_search "
                            + "WHERE MATCH(search_text) AGAINST(CONCAT(:keyword, '*') IN BOOLEAN MODE) "
                            + "ORDER BY MATCH(search_text) AGAINST(CONCAT(:keyword, '*') IN BOOLEAN MODE) DESC, created_at DESC",
            countQuery =
                    "SELECT count(*) FROM integrated_search WHERE MATCH(search_text) AGAINST(CONCAT(:keyword, '*') IN BOOLEAN MODE)",
            nativeQuery = true)
    Page<IntegratedSearch> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query(
            value =
                    "SELECT * FROM integrated_search "
                            + "WHERE domain_type = :domainType AND MATCH(search_text) AGAINST(CONCAT(:keyword, '*') IN BOOLEAN MODE) "
                            + "ORDER BY MATCH(search_text) AGAINST(CONCAT(:keyword, '*') IN BOOLEAN MODE) DESC, created_at DESC",
            countQuery =
                    "SELECT count(*) FROM integrated_search WHERE domain_type = :domainType AND MATCH(search_text) AGAINST(CONCAT(:keyword, '*') IN BOOLEAN MODE)",
            nativeQuery = true)
    Page<IntegratedSearch> searchByKeywordAndDomainType(
            @Param("keyword") String keyword,
            @Param("domainType") String domainType,
            Pageable pageable);

    Optional<IntegratedSearch> findByDomainTypeAndDomainId(String domainType, Long domainId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            "DELETE FROM IntegratedSearch i WHERE i.domainType = :domainType AND i.domainId = :domainId")
    void deleteByDomainTypeAndDomainId(
            @Param("domainType") String domainType, @Param("domainId") Long domainId);

    void deleteByTargetIdAndTargetType(Long targetId, String targetType);

    Optional<IntegratedSearch> findByTargetIdAndTargetType(Long targetId, String targetType);
}
