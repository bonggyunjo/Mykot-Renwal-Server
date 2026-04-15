package com.mrpd.server.domain.supporter.repository;

import com.mrpd.server.domain.supporter.entity.LicenseMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LicenseMasterRepository extends JpaRepository<LicenseMaster, Long> {
    List<LicenseMaster> findAllByTypeOrderByIsMajorDescNameAsc(String type);
    boolean existsByName(String name);
}
