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

    List<Post> findTop5ByOrderByLikeCountDescViewCountDesc();

    @Query(value = "SELECT * FROM post ORDER BY (like_count * 2 + view_count) DESC LIMIT 5", nativeQuery = true)
    List<Post> findRealTimePopularPosts();
}