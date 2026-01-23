package com.mrpd.server.domain.postlike.service;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.postlike.dto.response.PostLikeResponse;
import com.mrpd.server.domain.postlike.entity.PostLike;
import com.mrpd.server.domain.postlike.repository.PostLikeRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostService postService;
    private final UserService userService;

    @Transactional
    public RsData<PostLikeResponse> toggleLike(Long postId, Long userId) {

        Post post = postService.findById(postId);
        User user = userService.findById(userId);

        Optional<PostLike> existingLike = postLikeRepository.findByPostAndUser(post, user);
        String message;
        boolean isActive;

        if (existingLike.isPresent()) {
            PostLike like = existingLike.get();
            if (like.getIsActive()) {
                isActive = like.cancelLike();
                message = "좋아요를 취소했습니다.";
            } else {
                isActive = like.reactivateLike();
                message = "좋아요를 다시 눌렀습니다.";
            }
            postLikeRepository.save(like);
        } else {
            PostLike newLike = PostLike.builder()
                    .post(post)
                    .user(user)
                    .isActive(true)
                    .build();
            postLikeRepository.save(newLike);
            message = "좋아요를 눌렀습니다.";
            isActive = true;
        }

        long activeLikeCount = postLikeRepository.countByPostIdAndIsActiveTrue(postId);
        post.setLikeCount(activeLikeCount);
        PostLikeResponse response = PostLikeResponse.builder()
                .isActive(isActive)
                .likeCount(activeLikeCount)
                .build();

        return new RsData<>("200", message, response);
    }
}