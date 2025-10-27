package com.mrpd.server.domain.bookmark.entity;

import com.mrpd.server.domain.joboffer.entity.JobOffer;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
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

    @ManyToOne
    @JoinColumn(name = "job_offer_id")
    private JobOffer jobOffer;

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
