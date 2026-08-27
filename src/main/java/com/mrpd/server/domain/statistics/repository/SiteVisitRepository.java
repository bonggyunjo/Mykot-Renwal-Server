package com.mrpd.server.domain.statistics.repository;

import com.mrpd.server.domain.statistics.entity.SiteVisit;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SiteVisitRepository extends JpaRepository<SiteVisit, Long> {
    long countByVisitDate(LocalDate visitDate);

    long countByVisitDateBetween(LocalDate startDate, LocalDate endDate);

    @org.springframework.data.jpa.repository.Query(
            "SELECT COUNT(DISTINCT s.userId) FROM SiteVisit s WHERE s.visitDate = :visitDate AND s.userId IS NOT NULL")
    long countDistinctUserIdByVisitDate(
            @org.springframework.data.repository.query.Param("visitDate") LocalDate visitDate);

    @org.springframework.data.jpa.repository.Query(
            "SELECT COUNT(DISTINCT s.userId) FROM SiteVisit s WHERE s.visitDate BETWEEN :startDate AND :endDate AND s.userId IS NOT NULL")
    long countDistinctUserIdByVisitDateBetween(
            @org.springframework.data.repository.query.Param("startDate") LocalDate startDate,
            @org.springframework.data.repository.query.Param("endDate") LocalDate endDate);

    java.util.Optional<SiteVisit> findByDeviceIdAndVisitDate(String deviceId, LocalDate visitDate);
}
