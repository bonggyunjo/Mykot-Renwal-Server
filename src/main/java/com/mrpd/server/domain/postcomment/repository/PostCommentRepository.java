package com.mrpd.server.domain.postcomment.repository;

import com.mrpd.server.domain.postcomment.entity.PostComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 게시글 댓글(PostComment) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스
 * JPA를 통해 게시글 댓글 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface PostCommentRepository extends JpaRepository<PostComment, Long> {

    List<PostComment> findByPostIdOrderByCreatedAtDesc(Long postId);
    List<PostComment> findTop3ByPostIdOrderByCreatedAtDesc(Long postId);
    long countByUserId(Long userId);
}
