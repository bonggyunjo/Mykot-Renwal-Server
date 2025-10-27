package com.mrpd.server.domain.postlike.entity;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@SuperBuilder
@Getter
@Setter
@Table(name = "post_like")
@NoArgsConstructor
@AllArgsConstructor
public class PostLike extends BaseEntity {

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // 좋아요 취소 메서드
    public void cancelLike() {
        this.isActive = false;
    }

    // 좋아요 재활성화 메서드
    public void reactivateLike() {
        this.isActive = true;
    }

}
