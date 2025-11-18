package com.mrpd.server.domain.bookmark.service;

import com.mrpd.server.domain.bookmark.entity.BookMark;
import com.mrpd.server.domain.bookmark.repository.BookMarkRepository;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookMarkService {

    private final BookMarkRepository bookMarkRepository;
    private final PostService postService;
    private final UserService userService;

    @Transactional
    public RsData<?> toggleBookMark(Long postId, Long userId) {

        Post post = postService.findById(postId);

        User user = userService.findById(userId);

        // 기존 북마크 여부 확인
        Optional<BookMark> existingBookMark = bookMarkRepository.findByPostAndUser(post, user);

        if (existingBookMark.isPresent()) {
            BookMark bookMark = existingBookMark.get();
            if (bookMark.getIsActive()) {
                bookMark.cancelBookMark(); // 북마크 취소
                return new RsData<>("200", "북마크를 취소했습니다.");
            } else {
                bookMark.reactivateBookMark(); // 다시 활성화
                return new RsData<>("200", "북마크를 다시 추가했습니다.");
            }
        } else {
            BookMark newBookMark = BookMark.builder()
                    .post(post)
                    .user(user)
                    .isActive(true)
                    .build();
            bookMarkRepository.save(newBookMark);
            return new RsData<>("200", "북마크를 추가했습니다.");
        }
    }
}
