package com.mrpd.server.domain.bookmark.repository;

import com.mrpd.server.domain.bookmark.dto.response.CombinedBookMarkDto;
import com.mrpd.server.domain.bookmark.entity.BookMark;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.supporter.entity.Supporter;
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
 * 북마크(BookMark) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스 JPA를 통해 북마크 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface BookMarkRepository extends JpaRepository<BookMark, Long> {

    Optional<BookMark> findByPostAndUser(Post post, User user);

    boolean existsByPostIdAndUserIdAndIsActiveTrue(Long id, Long currentUserId);

    @Query(
            "SELECT b FROM BookMark b JOIN FETCH b.post p JOIN FETCH p.user "
                    + "WHERE b.user.id = :userId AND b.isActive = true ORDER BY b.id DESC")
    Page<BookMark> findActiveByUserId(@Param("userId") Long userId, Pageable pageable);

    Optional<BookMark> findByRouteAndUser(Route route, User user);

    @Query(
            "SELECT b FROM BookMark b WHERE b.user.id = :userId AND b.isActive = true AND b.route IS NOT NULL")
    Page<BookMark> findActiveRoutesByUserId(@Param("userId") Long userId, Pageable pageable);

    boolean existsByRouteIdAndUserIdAndIsActiveTrue(Long routeId, Long userId);

    Optional<BookMark> findBySupporterAndUser(Supporter supporter, User user);

    long countBySupporterIdAndIsActiveTrue(Long supporterId);

    boolean existsBySupporterIdAndUserIdAndIsActiveTrue(Long supporterId, Long userId);

    @Query(
            "SELECT b FROM BookMark b WHERE b.user.id = :userId AND b.supporter IS NOT NULL ORDER BY b.id DESC")
    Page<BookMark> findActiveSupportersByUserId(@Param("userId") Long userId, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("delete from BookMark b where b.supporter.id = :supporterId")
    void deleteBySupporterId(@Param("supporterId") Long supporterId);

    @Modifying(clearAutomatically = true)
    @Query("delete from BookMark b where b.route.id = :routeId")
    void deleteByRouteId(@Param("routeId") Long routeId);

    @Modifying(clearAutomatically = true)
    @Query("delete from BookMark b where b.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    @Query(
            value =
                    "SELECT "
                            + "  id AS id, "
                            + "  CASE "
                            + "    WHEN post_id IS NOT NULL THEN 'COMMUNITY' "
                            + "    WHEN route_id IS NOT NULL THEN 'ROUTE' "
                            + "    WHEN supporter_id IS NOT NULL THEN 'MATE' "
                            + "  END AS itemType, "
                            + "  created_at AS createdAt, "
                            + "  post_id AS postId, "
                            + "  route_id AS routeId, "
                            + "  supporter_id AS supporterId "
                            + "FROM book_mark "
                            + "WHERE user_id = :userId AND is_active = true "
                            + "ORDER BY created_at DESC",
            countQuery =
                    "SELECT COUNT(*) FROM book_mark WHERE user_id = :userId AND is_active = true",
            nativeQuery = true)
    Page<CombinedBookMarkDto> findCombinedBookmarks(
            @Param("userId") Long userId, Pageable pageable);

    long countByRouteIdAndIsActiveTrue(Long routeId);
}
