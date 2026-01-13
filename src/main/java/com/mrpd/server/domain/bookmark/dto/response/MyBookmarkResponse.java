package com.mrpd.server.domain.bookmark.dto.response;

import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.entity.Post;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.domain.Page;
import com.mrpd.server.domain.bookmark.entity.BookMark;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public class MyBookmarkResponse {
    private List<PostSummaryResponse> posts;
    private int totalPages;
    private long totalElements;

    public static MyBookmarkResponse of(Page<BookMark> bookmarkPage) {
        List<PostSummaryResponse> postDtos = bookmarkPage.getContent().stream()
                .map(bookmark -> {
                    Post post = bookmark.getPost();
                    return PostSummaryResponse.builder()
                            .id(post.getId())
                            .title(post.getTitle())
                            .content(post.getContent())
                            .category(post.getCategory())
                            .categoryName(post.getCategory().name())
                            .createdAt(post.getCreatedAt())
                            .viewCount(post.getViewCount())
                            .author(post.getUser().getNickname())
                            .isBookmarked(true)
                            .build();
                })
                .collect(Collectors.toList());

        return new MyBookmarkResponse(
                postDtos,
                bookmarkPage.getTotalPages(),
                bookmarkPage.getTotalElements()
        );
    }
}
