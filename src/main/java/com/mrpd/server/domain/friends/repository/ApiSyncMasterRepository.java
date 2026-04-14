package com.mrpd.server.domain.friends.repository;

import com.mrpd.server.domain.friends.entity.ApiSyncMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApiSyncMasterRepository extends JpaRepository <ApiSyncMaster, String> {
}
