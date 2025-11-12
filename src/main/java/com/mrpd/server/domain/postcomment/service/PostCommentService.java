package com.mrpd.server.domain.postcomment.service;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postcomment.dto.request.CreateCommentRequest;
import com.mrpd.server.domain.postcomment.dto.response.CreateCommentResponse;
import com.mrpd.server.domain.postcomment.entity.PostComment;
import com.mrpd.server.domain.postcomment.repository.PostCommentRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostCommentService {

    private final PostCommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserService userService;

    @Transactional
    public RsData<?> createComment(Long postId, Long userId, CreateCommentRequest request){

        PostComment saved = commentRepository.save(PostComment.builder()
                        .comment(request.getComment())
                        .post(findById(postId))
                        .user(userService.findById(userId))
                .build());

        CreateCommentResponse response = CreateCommentResponse.builder()
                .id(saved.getId())
                .userNickName(saved.getUser().getNickname())
                .comment(saved.getComment())
                .build();

        return new RsData<>("201","새로운 댓글이 생성되었습니다.", response);
    }

    public Post findById(Long postId){
        return postRepository.findById(postId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }
}
