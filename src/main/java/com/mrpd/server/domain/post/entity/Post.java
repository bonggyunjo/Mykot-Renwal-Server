package com.mrpd.server.domain.post.entity;

import com.mrpd.server.domain.bookmark.entity.BookMark;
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
 * 사용자가 작성한 게시글의 제목, 내용, 이미지, 동영상 및 관련 정보를 저장합니다.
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
public class Post extends BaseEntity {

    /** 게시글 제목 */
    @Column(name = "title", nullable = false)
    private String title;

    /** 게시글 내용 */
    @Column(name = "content", nullable = false)
    private String content;

    /** 게시글 이미지 경로들 (여러 개 가능) */
    @ElementCollection
    @CollectionTable(name = "post_images", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "image_path", length = 500)
    private List<String> imagePaths;

    /** 게시글 동영상 경로들 */
    @ElementCollection
    @CollectionTable(name = "post_videos", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "video_path", length = 500)
    private List<String> videoPaths;

    /** 이 게시글에 대한 좋아요 목록 */
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<PostLike> postLikes;

    /** 이 게시글에 대한 댓글 목록 */
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<PostComment> postComments;

    /** 이 구인 정보를 북마크한 목록 */
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<BookMark> bookMarks;

    /** 게시글을 작성한 사용자 */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(columnDefinition = "bigint default 0")
    private long viewCount;

    @Column(columnDefinition = "bigint default 0")
    private long likeCount;

    public void incrementViewCount() {
        this.viewCount++;
    }

    /** 게시글 카테고리 추가 */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private PostCategory category;
}
