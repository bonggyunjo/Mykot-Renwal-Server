package com.mrpd.server.domain.postlike.service;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.postlike.entity.PostLike;
import com.mrpd.server.domain.postlike.repository.PostLikeRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostService postService;
    private final UserService userService;

    @Transactional
    public RsData<?> toggleLike(Long postId, Long userId) {

        Post post = postService.findById(postId);

        User user = userService.findById(userId);

        // 기존 좋아요 여부 확인
        Optional<PostLike> existingLike = postLikeRepository.findByPostAndUser(post, user);

        if (existingLike.isPresent()) {
            PostLike like = existingLike.get();
            if (like.getIsActive()) {
                like.cancelLike(); // 좋아요 취소
                return new RsData<>("200", "좋아요를 취소했습니다.");
            } else {
                like.reactivateLike(); // 다시 활성화
                return new RsData<>("200", "좋아요를 다시 눌렀습니다.");
            }
        } else {
            PostLike newLike = PostLike.builder()
                    .post(post)
                    .user(user)
                    .isActive(true)
                    .build();
            postLikeRepository.save(newLike);
            return new RsData<>("200", "좋아요를 눌렀습니다.");
        }
    }
}
