package com.mrpd.server.domain.bookmark.entity;

import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * 북마크 정보를 나타내는 엔티티 클래스 사용자가 특정 구인 정보를 북마크한 기록을 저장합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Entity
@Table(name = "book_mark")
@NoArgsConstructor
@Setter
@Getter
@SuperBuilder
public class BookMark extends BaseEntity {

    /** 북마크 활성화 여부 (기본값: true) */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /** 북마크된 게시글 정보 */
    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne
    @JoinColumn(name = "route_id", nullable = true)
    private Route route;

    @ManyToOne
    @JoinColumn(name = "supporter_id", nullable = true)
    private Supporter supporter;

    /** 북마크를 등록한 사용자 */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /** 북마크를 취소합니다. isActive를 false로 설정하여 북마크를 비활성화합니다. */
    public void cancelBookMark() {
        this.isActive = false;
    }

    /** 북마크를 재활성화합니다. isActive를 true로 설정하여 북마크를 다시 활성화합니다. */
    public void reactivateBookMark() {
        this.isActive = true;
    }
}
