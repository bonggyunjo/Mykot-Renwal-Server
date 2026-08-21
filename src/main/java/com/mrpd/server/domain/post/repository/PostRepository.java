package com.mrpd.server.domain.post.repository;

import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.entity.PostCategory;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /** * [수정] 제목이 삭제되었으므로 내용(content)으로만 검색하도록 변경합니다. */
    Page<Post> findByContentContaining(String contentKeyword, Pageable pageable);

    /** 카테고리별 게시글 조회 (페이징) */
    @Query(
            "SELECT p FROM Post p JOIN FETCH p.user "
                    + "WHERE p.category = :category "
                    + "AND (p.isShared = true) "
                    + "AND (p.isHidden = false) "
                    + "AND (:currentUserId IS NULL OR p.user.id NOT IN (SELECT ub.blocked.id FROM UserBlock ub WHERE ub.blocker.id = :currentUserId)) "
                    + "ORDER BY p.id DESC")
    Page<Post> findByCategory(
            @Param("category") PostCategory category,
            @Param("currentUserId") Long currentUserId,
            Pageable pageable);

    @Query(
            "SELECT p FROM Post p WHERE "
                    + "(p.content LIKE %:keyword% OR p.tags LIKE %:keyword%) "
                    + "AND (:category IS NULL OR p.category = :category) "
                    + "AND p.user IS NOT NULL "
                    + "AND p.isHidden = false "
                    + "AND (:currentUserId IS NULL OR p.user.id NOT IN (SELECT ub.blocked.id FROM UserBlock ub WHERE ub.blocker.id = :currentUserId))")
    Page<Post> findByCategoryAndKeyword(
            @Param("category") PostCategory category,
            @Param("keyword") String keyword,
            @Param("currentUserId") Long currentUserId,
            Pageable pageable);

    @Query(
            "SELECT p FROM Post p JOIN FETCH p.user "
                    + "WHERE (p.isShared = true) "
                    + "AND (p.isHidden = false) "
                    + "AND (:currentUserId IS NULL OR p.user.id NOT IN (SELECT ub.blocked.id FROM UserBlock ub WHERE ub.blocker.id = :currentUserId)) "
                    + "ORDER BY p.viewCount DESC")
    List<Post> findRealTimePopularPosts(@Param("currentUserId") Long currentUserId);

    long countByUserId(Long userId);

    Page<Post> findAllByUserId(Long userId, Pageable pageable);

    List<Post> findAllByFriendsIdAndCategoryOrderByCreatedAtDesc(
            Long friendsId, PostCategory category);

    @Query(
            "SELECT p FROM Post p JOIN FETCH p.user "
                    + "WHERE (p.isShared = true) "
                    + "AND (p.isHidden = false) "
                    + "AND (:currentUserId IS NULL OR p.user.id NOT IN (SELECT ub.blocked.id FROM UserBlock ub WHERE ub.blocker.id = :currentUserId)) "
                    + "ORDER BY p.id DESC")
    Page<Post> findAllCommunityPosts(@Param("currentUserId") Long currentUserId, Pageable pageable);

    long countByFriendsIdAndCategory(Long friendsId, PostCategory category);

    List<Post> findAllByFriendsId(Long friendsId);

    List<Post> findAllByRouteIdAndCategoryOrderByCreatedAtDesc(Long routeId, PostCategory category);

    long countByRouteIdAndCategory(Long routeId, PostCategory category);

    List<Post> findAllByMateIdAndCategoryOrderByCreatedAtDesc(Long mateId, PostCategory category);

    long countByMateIdAndCategory(Long mateId, PostCategory category);

    List<Post> findAllByCategoryAndCreatedAtAfter(PostCategory category, Instant startOfMonth);

    Optional<Post> findFirstByCategoryOrderByCreatedAtDesc(PostCategory category);

    @Modifying
    @Query("UPDATE Post p SET p.mateId = null WHERE p.mateId = :mateId AND p.isShared = true")
    void anonymizeMateReviews(@Param("mateId") Long mateId);

    @Modifying
    @Query("UPDATE Post p SET p.routeId = null WHERE p.routeId = :routeId AND p.isShared = true")
    void anonymizeRouteReviews(@Param("routeId") Long routeId);

    List<Post> findAllByMateIdAndIsSharedFalse(Long mateId);

    List<Post> findAllByRouteIdAndIsSharedFalse(Long routeId);

    List<Post> findAllByFriendsIdAndIsSharedFalse(Long FriendsId);

    @Modifying
    @Query(
            "UPDATE Post p SET p.friendsId = null WHERE p.friendsId = :friendsId AND p.isShared = true")
    void anonymizeBenefitPartnerReviews(@Param("friendsId") Long FriendsId);

    @Query(
            "SELECT new com.mrpd.server.domain.post.dto.response.CreatePostResponse$SitemapDto(p.id, p.modifiedAt) "
                    + "FROM Post p")
    List<CreatePostResponse.SitemapDto> findSitemapData();

    void deleteByMateId(@Param("mateId") Long mateId);
}
