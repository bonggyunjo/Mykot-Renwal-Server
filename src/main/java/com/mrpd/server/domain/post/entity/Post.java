package com.mrpd.server.domain.post.entity;

import com.mrpd.server.domain.postcomment.entity.PostComment;
import com.mrpd.server.domain.postlike.entity.PostLike;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 게시글 정보를 나타내는 엔티티 클래스
 * 사용자가 작성한 게시글의 제목, 내용 및 관련 정보를 저장합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Entity
@Setter
@Getter
@SuperBuilder
@Table(name = "post")
@NoArgsConstructor
@AllArgsConstructor
public class Post extends BaseEntity {

    /** 게시글 제목 */
    @Column(name = "title", nullable = false)
    private String title;

    /** 게시글 내용 */
    @Column(name = "content", nullable = false)
    private String content;

    /** 이 게시글에 대한 좋아요 목록 */
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<PostLike> postLikes;

    /** 이 게시글에 대한 댓글 목록 */
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<PostComment> postComments;

    /** 게시글을 작성한 사용자 */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
