package com.mrpd.server.domain.bookmark.controller;

import com.mrpd.server.domain.bookmark.dto.response.MyBookmarkResponse;
import com.mrpd.server.domain.bookmark.service.BookMarkService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 북마크(BookMark) 관련 HTTP 요청을 처리하는 컨트롤러 클래스 게시글에 대한 북마크 추가/취소 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "북마크", description = "게시글 북마크 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/post")
public class BookMarkController {

    private final BookMarkService bookMarkService;

    /**
     * 게시글 북마크 토글 API
     *
     * <p>특정 게시글에 대한 북마크를 추가하거나 취소합니다. 이미 북마크가 있는 경우 취소하고, 없는 경우 추가합니다. 취소된 북마크가 있는 경우 다시 활성화합니다.
     *
     * @param postId 북마크할 게시글의 ID
     * @param securityUser 현재 로그인한 사용자 정보 (JWT 토큰에서 자동 주입)
     * @return 북마크 추가/취소 결과 응답
     */
    @Operation(
            summary = "게시글 북마크 토글",
            description = "특정 게시글에 대한 북마크를 추가하거나 취소합니다. 이미 북마크가 있는 경우 취소하고, 없는 경우 추가합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "북마크 토글 성공"),
                @ApiResponse(responseCode = "404", description = "게시글을 찾을 수 없음"),
                @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @PostMapping("/{postId}/bookmark")
    public RsData<?> createBookMark(
            @Parameter(description = "게시글 ID", required = true, example = "1")
                    @PathVariable("postId")
                    Long postId,
            @CurrentUser SecurityUser securityUser) {

        return bookMarkService.toggleBookMark(postId, securityUser.getId());
    }

    @Operation(summary = "내 북마크 목록 조회", description = "내가 북마크한 게시글들을 페이징하여 조회합니다.")
    @GetMapping("/me/bookmarks") // GET /api/v1/post/me/bookmarks
    public RsData<MyBookmarkResponse> getMyBookmarks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser SecurityUser securityUser) {

        Pageable pageable = PageRequest.of(page - 1, size);
        return bookMarkService.getMyBookmarks(securityUser.getId(), pageable);
    }

    @GetMapping("/me/combined-bookmarks")
    public RsData<Map<String, Object>> getMyCombinedBookmarks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser SecurityUser securityUser) {

        Pageable pageable = PageRequest.of(page - 1, size);
        return bookMarkService.getMyCombinedBookmarks(securityUser.getId(), pageable);
    }
}
