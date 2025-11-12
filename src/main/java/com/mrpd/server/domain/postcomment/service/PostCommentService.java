package com.mrpd.server.domain.postcomment.service;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postcomment.dto.request.CreateCommentRequest;
import com.mrpd.server.domain.postcomment.dto.response.PostCommentSummaryResponse;
import com.mrpd.server.domain.postcomment.entity.PostComment;
import com.mrpd.server.domain.postcomment.repository.PostCommentRepository;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostCommentService {

    private final PostCommentRepository postCommentRepository;
    private final PostRepository postRepository;
    private final UserService userService;

    @Transactional
    public RsData<PostCommentSummaryResponse> createComment(Long postId, Long userId, CreateCommentRequest request){

        PostComment saved = postCommentRepository.save(PostComment.builder()
                        .comment(request.getComment())
                        .post(findPostById(postId))
                        .user(userService.findById(userId))
                .build());

        PostCommentSummaryResponse response = PostCommentSummaryResponse.builder()
                .id(saved.getId())
                .createdAt(saved.getCreatedAt())
                .comment(saved.getComment())
                .author(saved.getUser().getNickname())
                .build();

        return new RsData<>("201","새로운 댓글이 생성되었습니다.", response);
    }

    @Transactional
    public RsData<PostCommentSummaryResponse> updateComment(Long postCommentId, Long userId, CreateCommentRequest request){

        PostComment postComment = findCommentById(postCommentId);

        if(isOwner(postComment, userId)){

            postComment.setComment(request.getComment());

            PostCommentSummaryResponse response = PostCommentSummaryResponse.builder()
                    .author(postComment.getUser().getNickname())
                    .comment(postComment.getComment())
                    .createdAt(postComment.getCreatedAt())
                    .id(postComment.getId())
                    .build();

            return new RsData<>("200","댓글이 업데이트 되었습니다.",response);
        }else {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    @Transactional
    public ResponseEntity<Void> deleteComment(Long postCommentId, Long userId){

        PostComment postComment = findCommentById(postCommentId);

        if(isOwner(postComment, userId)){

            postCommentRepository.delete(postComment);

            return ResponseEntity.noContent().build();
        }else{
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    @Transactional
    public RsData<List<PostCommentSummaryResponse>> getAllComment(Long postId){

        List<PostComment> postComments = postCommentRepository.findByPostIdOrderByCreatedAtDesc(postId);

        List<PostCommentSummaryResponse> response= postComments.stream().map(
                postComment -> PostCommentSummaryResponse.builder()
                        .comment(postComment.getComment())
                        .id(postComment.getId())
                        .author(postComment.getUser().getNickname())
                        .createdAt(postComment.getCreatedAt())
                        .build())
                .toList();

        return new RsData<>("200", "해당 게시글의 모든 댓글을 조회하였습니다.", response);
    }

    @Transactional
    public List<PostCommentSummaryResponse> getTop3PostComment(Long postId){

        List<PostComment> postComments = postCommentRepository.findTop3ByPostIdOrderByCreatedAtDesc(postId);

        return postComments.stream().map(
                        postComment -> PostCommentSummaryResponse.builder()
                                .comment(postComment.getComment())
                                .id(postComment.getId())
                                .author(postComment.getUser().getNickname())
                                .createdAt(postComment.getCreatedAt())
                                .build())
                .toList();
    }

    public Post findPostById(Long postId){
        return postRepository.findById(postId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }

    public PostComment findCommentById(Long postCommentId){
        return postCommentRepository.findById(postCommentId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }

    private boolean isOwner(PostComment postComment, Long userId){
        return postComment.getUser().getId().equals(userId);
    }
}
