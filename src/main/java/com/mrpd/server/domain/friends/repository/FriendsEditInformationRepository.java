package com.mrpd.server.domain.friends.repository;

import com.mrpd.server.domain.friends.entity.FriendsEditInformation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface FriendsEditInformationRepository
        extends JpaRepository<FriendsEditInformation, Long> {

    @Query(
            "SELECT DISTINCT f FROM FriendsEditInformation f "
                    + "JOIN FETCH f.benefitPartner "
                    + "JOIN FETCH f.user "
                    + "LEFT JOIN FETCH f.images "
                    + "ORDER BY f.createdAt DESC")
    List<FriendsEditInformation> findAllByOrderByCreatedAtDesc();

    @Query(
            "SELECT DISTINCT f FROM FriendsEditInformation f "
                    + "JOIN FETCH f.benefitPartner "
                    + "JOIN FETCH f.user "
                    + "LEFT JOIN FETCH f.images "
                    + "WHERE f.status = :status "
                    + "ORDER BY f.createdAt DESC")
    List<FriendsEditInformation> findAllByStatusOrderByCreatedAtDesc(
            FriendsEditInformation.RequestStatus status);

    List<FriendsEditInformation> findAllByBenefitPartnerIdOrderByCreatedAtDesc(Long friendsId);

    List<FriendsEditInformation> findAllByUserIdOrderByCreatedAtDesc(Long userId);
}
