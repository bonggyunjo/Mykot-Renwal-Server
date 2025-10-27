package com.mrpd.server.domain.postlike.entity;

import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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

    // 좋아요 취소 메서드
    public void cancelLike() {
        this.isActive = false;
    }

    // 좋아요 재활성화 메서드
    public void reactivateLike() {
        this.isActive = true;
    }

}
