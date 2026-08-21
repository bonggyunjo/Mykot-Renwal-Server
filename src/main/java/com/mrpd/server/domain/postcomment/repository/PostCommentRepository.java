package com.mrpd.server.domain.postcomment.repository;

import com.mrpd.server.domain.postcomment.entity.PostComment;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 게시글 댓글(PostComment) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스 JPA를 통해 게시글 댓글 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface PostCommentRepository extends JpaRepository<PostComment, Long> {

    List<PostComment> findByPostIdAndIsHiddenFalseOrderByCreatedAtDesc(Long postId);

    List<PostComment> findTop3ByPostIdAndIsHiddenFalseOrderByCreatedAtDesc(Long postId);

    long countByUserId(Long userId);

    // 내가 쓴 댓글 조회 (페이징 + 최신순)
    @Query(
            "SELECT c FROM PostComment c JOIN FETCH c.post WHERE c.user.id = :userId ORDER BY c.createdAt DESC")
    Page<PostComment> findAllByUserId(@Param("userId") Long userId, Pageable pageable);

    long countByPostId(Long postId);
}
