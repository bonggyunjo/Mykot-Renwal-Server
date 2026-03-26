package com.mrpd.server.domain.post.repository;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.entity.PostCategory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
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
                    + "ORDER BY p.id DESC")
    Page<Post> findByCategory(@Param("category") PostCategory category, Pageable pageable);

    /** * [수정] 카테고리 내 키워드 검색 시 p.title 조건을 제거합니다. */
    @Query(
            "SELECT p FROM Post p WHERE p.category = :category "
                    + "AND (p.isShared = true) "
                    + "AND (p.content LIKE %:keyword%)") // p.title 조건 삭제
    Page<Post> findByCategoryAndKeyword(
            @Param("category") PostCategory category,
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query(
            "SELECT p FROM Post p JOIN FETCH p.user "
                    + "WHERE (p.isShared = true) "
                    + "ORDER BY p.viewCount DESC")
    List<Post> findRealTimePopularPosts();

    long countByUserId(Long userId);

    Page<Post> findAllByUserId(Long userId, Pageable pageable);

    List<Post> findAllByFriendsIdAndCategoryOrderByCreatedAtDesc(
            Long friendsId, PostCategory category);

    @Query(
            "SELECT p FROM Post p JOIN FETCH p.user "
                    + "WHERE (p.isShared = true) "
                    + "ORDER BY p.id DESC")
    Page<Post> findAllCommunityPosts(Pageable pageable);

    long countByFriendsIdAndCategory(Long friendsId, PostCategory category);

    List<Post> findAllByFriendsId(Long friendsId);

    List<Post> findAllByRouteIdAndCategoryOrderByCreatedAtDesc(Long routeId, PostCategory category);

    long countByRouteIdAndCategory(Long routeId, PostCategory category);

    List<Post> findAllByMateIdAndCategoryOrderByCreatedAtDesc(Long mateId, PostCategory category);

    long countByMateIdAndCategory(Long mateId, PostCategory category);
    List<Post> findAllByCategoryAndCreatedAtAfter(PostCategory category, LocalDateTime startOfMonth);
    Optional<Post> findFirstByCategoryOrderByCreatedAtDesc(PostCategory category);
}
