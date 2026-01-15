package com.mrpd.server.domain.friends.repository;

import com.mrpd.server.domain.friends.entity.FriendsImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FriendsImageRepository extends JpaRepository<FriendsImage, Long> {
}
