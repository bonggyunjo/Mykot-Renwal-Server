package com.mrpd.server.domain.bookmark.dto.response;

import com.mrpd.server.domain.bookmark.entity.BookMark;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.domain.Page;

@Translate
@Getter
@AllArgsConstructor
@Schema(description = "내 북마크 목록 조회 응답 데이터")
public class MyBookmarkResponse {

    @Schema(description = "북마크한 게시글 목록")
    private List<PostSummaryResponse> posts;

    @Schema(description = "전체 페이지 수", example = "5")
    private int totalPages;

    @Schema(description = "전체 북마크 개수", example = "42")
    private long totalElements;

    public static MyBookmarkResponse of(Page<BookMark> bookmarkPage) {
        List<PostSummaryResponse> postDtos =
                bookmarkPage.getContent().stream()
                        .map(
                                bookmark -> {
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
                postDtos, bookmarkPage.getTotalPages(), bookmarkPage.getTotalElements());
    }
}
