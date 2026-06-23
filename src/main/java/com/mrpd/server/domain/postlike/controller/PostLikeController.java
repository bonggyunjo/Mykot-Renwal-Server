package com.mrpd.server.domain.postlike.controller;

import com.mrpd.server.domain.postlike.dto.response.CombinedLikePageResponse;
import com.mrpd.server.domain.postlike.dto.response.PostLikeResponse;
import com.mrpd.server.domain.postlike.service.PostLikeService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 게시글 좋아요(PostLike) 관련 API를 제공하는 컨트롤러 게시글에 대한 좋아요 추가/취소 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "좋아요", description = "게시글 좋아요 관리 API")
@RestController
@RequestMapping("/api/v1/post")
@RequiredArgsConstructor
public class PostLikeController {

    private final PostLikeService postLikeService;

    /**
     * 게시글 좋아요 토글 API
     *
     * <p>특정 게시글에 대한 좋아요를 추가하거나 취소합니다. 이미 좋아요가 있는 경우 취소하고, 없는 경우 추가합니다.
     *
     * @param postId 좋아요할 게시글의 ID
     * @param user 현재 로그인한 사용자 정보 (JWT 토큰에서 자동 주입)
     * @return 좋아요 추가/취소 결과 응답
     */
    @Operation(
            summary = "게시글 좋아요 토글",
            description = "특정 게시글에 대한 좋아요를 추가하거나 취소합니다. 이미 좋아요가 있는 경우 취소하고, 없는 경우 추가합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "좋아요 토글 성공"),
                @ApiResponse(responseCode = "404", description = "게시글을 찾을 수 없음"),
                @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @PostMapping("/{postId}/like")
    public RsData<PostLikeResponse> toggleLike(
            @Parameter(description = "게시글 ID", required = true, example = "1")
                    @PathVariable("postId")
                    Long postId,
            @CurrentUser SecurityUser user) {
        return postLikeService.toggleLike(postId, user.getId());
    }

    @GetMapping("/combined")
    public RsData<CombinedLikePageResponse> getCombinedLikes(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @CurrentUser SecurityUser user
    ) {

        return postLikeService.getCombinedLikes(page, size, user.getId());
    }
}
