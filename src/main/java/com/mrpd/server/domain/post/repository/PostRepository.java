package com.mrpd.server.domain.post.repository;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.entity.PostCategory;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByTitleContainingOrContentContaining(
            String titleKeyword, String contentKeyword, Pageable pageable);

    /** 카테고리별 게시글 조회 (페이징) 홈 화면에서 '질문/답변' 등 특정 탭을 눌렀을 때 사용합니다. */
    @Query(
            "SELECT p FROM Post p JOIN FETCH p.user "
                    + "WHERE p.category = :category "
                    + "AND (p.friendsId IS NULL OR p.isShared = true) "
                    + "ORDER BY p.id DESC")
    Page<Post> findByCategory(@Param("category") PostCategory category, Pageable pageable);

    /** 카테고리 내 키워드 검색 (페이징) 특정 카테고리(예: 일상공유) 안에서만 검색 결과가 나오도록 필터링합니다. */
    @Query(
            "SELECT p FROM Post p WHERE p.category = :category "
                    + "AND (p.friendsId IS NULL OR p.isShared = true) "
                    + "AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%)")
    Page<Post> findByCategoryAndKeyword(
            @Param("category") PostCategory category,
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query(
            "SELECT p FROM Post p JOIN FETCH p.user "
                    + "WHERE (p.friendsId IS NULL OR p.isShared = true) "
                    + "ORDER BY p.viewCount DESC")
    List<Post> findRealTimePopularPosts();

    long countByUserId(Long userId);

    Page<Post> findAllByUserId(Long userId, Pageable pageable);

    List<Post> findAllByFriendsIdAndCategoryOrderByCreatedAtDesc(
            Long friendsId, PostCategory category);

    @Query(
            "SELECT p FROM Post p JOIN FETCH p.user "
                    + "WHERE (p.friendsId IS NULL OR p.isShared = true) "
                    + "ORDER BY p.id DESC")
    Page<Post> findAllCommunityPosts(Pageable pageable);

    long countByFriendsIdAndCategory(Long friendsId, PostCategory category);
}
