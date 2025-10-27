package com.mrpd.server.domain.bookmark.entity;

import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "book_mark")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@SuperBuilder
public class BookMark extends BaseEntity {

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
