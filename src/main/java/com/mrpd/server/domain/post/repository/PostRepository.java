package com.mrpd.server.domain.post.repository;

import com.mrpd.server.domain.post.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByTitleContainingOrContentContaining(String titleKeyword, String contentKeyword, Pageable pageable);

    @Query("SELECT p FROM Post p JOIN FETCH p.user ORDER BY p.viewCount DESC")
    List<Post> findTop5ByOrderByViewCountDesc();

    @Query("SELECT p FROM Post p JOIN FETCH p.user ORDER BY (p.viewCount) DESC")
    List<Post> findRealTimePopularPosts();
}