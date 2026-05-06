package com.mrpd.server.domain.search.repository;

import com.mrpd.server.domain.search.entity.IntegratedSearch;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IntegratedSearchRepository extends JpaRepository<IntegratedSearch, Long> {
    @Query(value =
            "SELECT * FROM integrated_search "
            + "WHERE MATCH(search_text) AGAINST(CONCAT(:keyword, '*') IN BOOLEAN MODE) "
            + "ORDER BY created_at DESC", 
            nativeQuery = true)
    List<IntegratedSearch> searchByKeyword(@Param("keyword") String keyword);

    Optional<IntegratedSearch> findByDomainTypeAndDomainId(String domainType, Long domainId);

    void deleteByDomainTypeAndDomainId(String domainType, Long domainId);

    void deleteByTargetIdAndTargetType(Long targetId, String targetType);

    Optional<IntegratedSearch> findByTargetIdAndTargetType(Long targetId, String targetType);
}