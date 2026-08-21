package com.mrpd.server.domain.postcomment.entity;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 게시글 댓글 정보를 나타내는 엔티티 클래스 게시글에 작성된 댓글의 내용 및 작성자 정보를 저장합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@Table(name = "post_comment")
public class PostComment extends BaseEntity {

    /** 댓글 내용 */
    @Column(name = "comment", nullable = false, columnDefinition = "TEXT")
    private String comment;

    /** 댓글이 달린 게시글 */
    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    /** 댓글을 작성한 사용자 */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /** 누적 신고 횟수 */
    @Column(columnDefinition = "int default 0")
    @Builder.Default
    private int reportCount = 0;

    /** 숨김(블라인드) 처리 여부 */
    @Column(name = "is_hidden", nullable = false)
    @Builder.Default
    private boolean isHidden = false;
}
