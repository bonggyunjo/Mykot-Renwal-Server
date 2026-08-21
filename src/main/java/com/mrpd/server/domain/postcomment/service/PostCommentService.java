package com.mrpd.server.domain.postcomment.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postcomment.dto.request.CreateCommentRequest;
import com.mrpd.server.domain.postcomment.dto.response.MyCommentResponse;
import com.mrpd.server.domain.postcomment.dto.response.PostCommentSummaryResponse;
import com.mrpd.server.domain.postcomment.entity.PostComment;
import com.mrpd.server.domain.postcomment.repository.PostCommentRepository;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.firebase.FirebaseService;
import com.mrpd.server.global.rsdata.RsData;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 게시글 댓글(PostComment) 관련 비즈니스 로직을 처리하는 서비스 클래스 게시글 댓글의 생성, 조회, 수정, 삭제 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
public class PostCommentService {

    private final PostCommentRepository postCommentRepository;
    private final PostRepository postRepository;
    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final SupporterRepository supporterRepository;
    private final FirebaseService firebaseService;

    /**
     * 새로운 댓글을 생성합니다.
     *
     * @param postId 댓글을 작성할 게시글의 ID
     * @param userId 댓글을 작성할 사용자의 ID
     * @param request 댓글 생성 요청 데이터
     * @return 생성된 댓글 응답 데이터 (201 상태 코드)
     * @throws BusinessLogicException 게시글을 찾을 수 없는 경우
     */
    @Transactional
    public RsData<PostCommentSummaryResponse> createComment(
            Long postId, Long userId, CreateCommentRequest request) {

        Post post = findPostById(postId);

        PostComment saved =
                postCommentRepository.save(
                        PostComment.builder()
                                .comment(request.getComment())
                                .post(post)
                                .user(userService.findById(userId))
                                .build());

        Optional<Supporter> supporterOpt = supporterRepository.findByUserId(userId);
        boolean isMate = supporterRepository.existsByUserIdAndStatus(userId, Status.APPROVED);
        Long mateId = isMate ? supporterOpt.get().getId() : null;

        PostCommentSummaryResponse response =
                PostCommentSummaryResponse.builder()
                        .id(saved.getId())
                        .createdAt(saved.getCreatedAt())
                        .comment(saved.getComment())
                        .author(saved.getUser().getNickname())
                        .authorProfile(saved.getUser().getProfile())
                        .isMate(isMate)
                        .mateId(mateId)
                        .build();

        // 작성자와 댓글러가 다른 경우 푸시 알림 발송
        Long postAuthorId = post.getUser().getId();
        if (!postAuthorId.equals(userId)) {
            String shortContent =
                    post.getContent() != null && post.getContent().length() > 15
                            ? post.getContent().substring(0, 15) + "..."
                            : post.getContent();

            firebaseService.sendPostCommentPushNotification(
                    postAuthorId,
                    saved.getUser().getNickname(),
                    shortContent != null ? shortContent : "게시글",
                    post.getId());
        }

        return new RsData<>("201", "새로운 댓글이 생성되었습니다.", response);
    }

    /**
     * 특정 댓글을 수정합니다. 작성자만 수정할 수 있으며, 작성자가 아닌 경우 예외가 발생합니다.
     *
     * @param postCommentId 수정할 댓글의 ID
     * @param userId 요청한 사용자의 ID (작성자 확인용)
     * @param request 댓글 수정 요청 데이터
     * @return 수정된 댓글 응답 데이터 (200 상태 코드)
     * @throws BusinessLogicException 댓글을 찾을 수 없거나 작성자가 아닌 경우
     */
    @Transactional
    public RsData<PostCommentSummaryResponse> updateComment(
            Long postCommentId, Long userId, CreateCommentRequest request) {

        PostComment postComment = findCommentById(postCommentId);

        if (isOwner(postComment, userId)) {

            postComment.setComment(request.getComment());

            PostCommentSummaryResponse response =
                    PostCommentSummaryResponse.builder()
                            .author(postComment.getUser().getNickname())
                            .comment(postComment.getComment())
                            .createdAt(postComment.getCreatedAt())
                            .id(postComment.getId())
                            .build();

            return new RsData<>("200", "댓글이 업데이트 되었습니다.", response);
        } else {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    /**
     * 특정 댓글을 삭제합니다. 작성자만 삭제할 수 있으며, 작성자가 아닌 경우 예외가 발생합니다.
     *
     * @param postCommentId 삭제할 댓글의 ID
     * @param userId 요청한 사용자의 ID (작성자 확인용)
     * @return 삭제 성공 응답 (204 No Content)
     * @throws BusinessLogicException 댓글을 찾을 수 없거나 작성자가 아닌 경우
     */
    @Transactional
    public ResponseEntity<Void> deleteComment(Long postCommentId, Long userId) {
        PostComment postComment = findCommentById(postCommentId);

        User requester =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        boolean isOwner = isOwner(postComment, userId);
        boolean isAdmin = requester.isAdmin();

        if (isOwner || isAdmin) {
            postCommentRepository.delete(postComment);
            return ResponseEntity.noContent().build();
        } else {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    /**
     * 특정 게시글의 모든 댓글을 조회합니다. 최신순(createdAt DESC)으로 정렬됩니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 댓글 목록 응답 데이터 (200 상태 코드)
     * @throws BusinessLogicException 게시글을 찾을 수 없는 경우
     */
    @Transactional
    public RsData<List<PostCommentSummaryResponse>> getAllComment(Long postId) {

        List<PostComment> postComments =
                postCommentRepository.findByPostIdAndIsHiddenFalseOrderByCreatedAtDesc(postId);

        List<PostCommentSummaryResponse> response =
                postComments.stream()
                        .map(
                                postComment -> {
                                    Long commentUserId = postComment.getUser().getId();
                                    String profilePath = postComment.getUser().getProfile();
                                    String fullProfileUrl =
                                            fileStorageService.getProfileImageUrl(profilePath);
                                    Optional<Supporter> supporterOpt =
                                            supporterRepository.findByUserId(commentUserId);
                                    boolean isMate =
                                            supporterRepository.existsByUserIdAndStatus(
                                                    commentUserId, Status.APPROVED);
                                    Long mateId = isMate ? supporterOpt.get().getId() : null;

                                    return PostCommentSummaryResponse.builder()
                                            .userId(commentUserId)
                                            .comment(postComment.getComment())
                                            .id(postComment.getId())
                                            .author(postComment.getUser().getNickname())
                                            .createdAt(postComment.getCreatedAt())
                                            .authorProfile(fullProfileUrl)
                                            .isMate(isMate)
                                            .mateId(mateId)
                                            .build();
                                })
                        .toList();

        return new RsData<>("200", "해당 게시글의 모든 댓글을 조회하였습니다.", response);
    }

    /**
     * 특정 게시글의 최신 댓글 3개를 조회합니다. 최신순(createdAt DESC)으로 정렬됩니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 최신 댓글 3개 목록
     */
    @Transactional
    public List<PostCommentSummaryResponse> getTop3PostComment(Long postId) {

        List<PostComment> postComments =
                postCommentRepository.findTop3ByPostIdAndIsHiddenFalseOrderByCreatedAtDesc(postId);

        return postComments.stream()
                .map(
                        postComment ->
                                PostCommentSummaryResponse.builder()
                                        .comment(postComment.getComment())
                                        .id(postComment.getId())
                                        .author(postComment.getUser().getNickname())
                                        .createdAt(postComment.getCreatedAt())
                                        .build())
                .toList();
    }

    /**
     * ID로 게시글을 조회합니다. 조회 실패 시 예외를 발생시킵니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 조회된 게시글 엔티티
     * @throws BusinessLogicException 게시글을 찾을 수 없는 경우
     */
    public Post findPostById(Long postId) {
        return postRepository
                .findById(postId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }

    /**
     * ID로 댓글을 조회합니다. 조회 실패 시 예외를 발생시킵니다.
     *
     * @param postCommentId 조회할 댓글의 ID
     * @return 조회된 댓글 엔티티
     * @throws BusinessLogicException 댓글을 찾을 수 없는 경우
     */
    public PostComment findCommentById(Long postCommentId) {
        return postCommentRepository
                .findById(postCommentId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }

    /**
     * 댓글의 작성자인지 확인합니다.
     *
     * @param postComment 확인할 댓글 엔티티
     * @param userId 확인할 사용자의 ID
     * @return 작성자이면 true, 아니면 false
     */
    private boolean isOwner(PostComment postComment, Long userId) {
        return postComment.getUser().getId().equals(userId);
    }

    /** 내가 쓴 댓글 목록 조회 */
    @Transactional(readOnly = true)
    public RsData<Page<MyCommentResponse>> getMyComments(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);

        // Repository 호출
        Page<PostComment> commentPage = postCommentRepository.findAllByUserId(userId, pageable);

        // Entity -> DTO 변환
        Page<MyCommentResponse> dtoPage =
                commentPage.map(
                        comment ->
                                MyCommentResponse.builder()
                                        .id(comment.getId())
                                        .comment(comment.getComment())
                                        .createdAt(comment.getCreatedAt())
                                        .postId(comment.getPost().getId())
                                        .build());

        return new RsData<>("200", "내 댓글 조회 성공", dtoPage);
    }
}
