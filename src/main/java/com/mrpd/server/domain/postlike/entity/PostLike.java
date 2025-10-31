package com.mrpd.server.domain.postlike.entity;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * 게시글 좋아요 정보를 나타내는 엔티티 클래스
 * 사용자가 특정 게시글에 좋아요를 누른 기록을 저장합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Entity
@SuperBuilder
@Getter
@Setter
@Table(name = "post_like")
@NoArgsConstructor
@AllArgsConstructor
public class PostLike extends BaseEntity {

    /** 좋아요 활성화 여부 (기본값: true) */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /** 좋아요가 눌린 게시글 */
    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    /** 좋아요를 누른 사용자 */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * 좋아요를 취소합니다.
     * isActive를 false로 설정하여 좋아요를 비활성화합니다.
     */
    public void cancelLike() {
        this.isActive = false;
    }

    /**
     * 좋아요를 재활성화합니다.
     * isActive를 true로 설정하여 좋아요를 다시 활성화합니다.
     */
    public void reactivateLike() {
        this.isActive = true;
    }
}
