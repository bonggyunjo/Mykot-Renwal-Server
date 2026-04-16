package com.mrpd.server.domain.supporter.repository;

import com.mrpd.server.domain.supporter.entity.LicenseMaster;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LicenseMasterRepository extends JpaRepository<LicenseMaster, Long> {
    List<LicenseMaster> findAllByTypeOrderByIsMajorDescNameAsc(String type);

    boolean existsByName(String name);
}
