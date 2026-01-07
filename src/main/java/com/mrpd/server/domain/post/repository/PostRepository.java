package com.mrpd.server.domain.post.repository;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.entity.PostCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByTitleContainingOrContentContaining(String titleKeyword, String contentKeyword, Pageable pageable);

    /**
     * 카테고리별 게시글 조회 (페이징)
     * 홈 화면에서 '질문/답변' 등 특정 탭을 눌렀을 때 사용합니다.
     */
    Page<Post> findByCategory(PostCategory category, Pageable pageable);

    /**
     * 카테고리 내 키워드 검색 (페이징)
     * 특정 카테고리(예: 일상공유) 안에서만 검색 결과가 나오도록 필터링합니다.
     */
    @Query("SELECT p FROM Post p WHERE p.category = :category AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%)")
    Page<Post> findByCategoryAndKeyword(@Param("category") PostCategory category, @Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT p FROM Post p JOIN FETCH p.user ORDER BY (p.viewCount) DESC")
    List<Post> findRealTimePopularPosts();

    // 특정 유저가 작성한 게시글 개수 조회
    long countByUserId(Long userId);
    // 특정 유저가 쓴 글 목록 조회 (페이징 포함)
    Page<Post> findAllByUserId(Long userId, Pageable pageable);

    List<Post> findAllByFriendsIdAndCategoryOrderByCreatedAtDesc(Long friendsId, PostCategory category);
    Page<Post> findByIsSharedTrue(Pageable pageable);
}