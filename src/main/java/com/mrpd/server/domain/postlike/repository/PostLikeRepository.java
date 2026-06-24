package com.mrpd.server.domain.postlike.repository;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.postlike.dto.response.CombinedLikeDto;
import com.mrpd.server.domain.postlike.entity.PostLike;
import com.mrpd.server.domain.user.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 게시글 좋아요(PostLike) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스 JPA를 통해 게시글 좋아요 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    Optional<PostLike> findByPostAndUser(Post post, User user);

    boolean existsByPostIdAndUserIdAndIsActiveTrue(Long postId, Long userId);

    long countByPostIdAndIsActiveTrue(Long postId);

    long countByUserIdAndIsActiveTrue(Long userId);

    @Query(
            "SELECT l.post FROM PostLike l WHERE l.user.id = :userId AND l.isActive = true ORDER BY l.createdAt DESC")
    Page<Post> findAllPostByUserId(@Param("userId") Long userId, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("update PostLike pl set pl.user = null where pl.user.id = :userId")
    void anonymizeUserLikes(@Param("userId") Long userId);

    @Query(
            value =
                    "SELECT  post_id AS id, 'COMMUNITY' AS itemType, created_at AS createdAt FROM post_like WHERE user_id = :userId AND is_active = true "
                            + "UNION ALL "
                            + "SELECT supporter_id AS id, 'MATE' AS itemType, created_at AS createdAt FROM book_mark WHERE user_id = :userId AND supporter_id IS NOT NULL AND is_active = true "
                            + "UNION ALL "
                            + "SELECT route_id AS id, 'ROUTE' AS itemType, created_at AS createdAt FROM route_like WHERE user_id = :userId AND is_active = true "
                            + "UNION ALL "
                            + "SELECT route_item_id AS id, 'ROUTE_ITEM' AS itemType, created_at AS createdAt FROM route_item_like WHERE user_id = :userId AND is_active = true "
                            + "ORDER BY createdAt DESC",
            countQuery =
                    "SELECT COUNT(*) FROM ("
                            + "  SELECT post_id FROM post_like WHERE user_id = :userId AND is_active = true "
                            + "  UNION ALL "
                            + "  SELECT supporter_id FROM book_mark WHERE user_id = :userId AND supporter_id IS NOT NULL AND is_active = true"
                            + "  UNION ALL "
                            + "  SELECT route_id FROM route_like WHERE user_id = :userId AND is_active = true"
                            + "  UNION ALL "
                            + "  SELECT route_item_id FROM route_item_like WHERE user_id = :userId AND is_active = true"
                            + ") AS total",
            nativeQuery = true)
    Page<CombinedLikeDto> findCombinedLikes(@Param("userId") Long userId, Pageable pageable);

    @Query(
            value =
                    "SELECT "
                            + "  (SELECT COUNT(*) FROM post_like WHERE user_id = :userId AND is_active = true) + "
                            + "  (SELECT COUNT(*) FROM book_mark WHERE user_id = :userId AND supporter_id IS NOT NULL AND is_active = true) + "
                            + "  (SELECT COUNT(*) FROM route_like WHERE user_id = :userId AND is_active = true) + "
                            + "  (SELECT COUNT(*) FROM route_item_like WHERE user_id = :userId AND is_active = true)",
            nativeQuery = true)
    long countCombinedLikesByUserId(@Param("userId") Long userId);
}
