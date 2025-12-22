package com.mrpd.server.domain.post.repository;

import com.mrpd.server.domain.post.entity.Post;
import org.springframework.data.domain.Page; // [수정] 중요!
import org.springframework.data.domain.Pageable; // [수정] 중요!
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


/**
 * 게시글(Post) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스
 * JPA를 통해 게시글 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    Page<Post> findByTitleContainingOrContentContaining(String titleKeyword, String contentKeyword, Pageable pageable);
}