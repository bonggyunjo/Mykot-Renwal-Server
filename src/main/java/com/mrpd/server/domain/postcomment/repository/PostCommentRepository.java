package com.mrpd.server.domain.postcomment.repository;

import com.mrpd.server.domain.postcomment.entity.PostComment;
import jakarta.persistence.Entity;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
public interface PostCommentRepository extends JpaRepository<PostComment, Long> {
}
