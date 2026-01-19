package com.mrpd.server.domain.postcomment.controller;

import com.mrpd.server.domain.postcomment.dto.request.CreateCommentRequest;
import com.mrpd.server.domain.postcomment.dto.response.MyCommentResponse;
import com.mrpd.server.domain.postcomment.dto.response.PostCommentSummaryResponse;
import com.mrpd.server.domain.postcomment.service.PostCommentService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 게시글 댓글(PostComment) 관련 API를 제공하는 컨트롤러
 * 게시글 댓글의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "댓글", description = "게시글 댓글 관리 API")
@RestController
@RequestMapping("/api/v1/post")
@RequiredArgsConstructor
public class PostCommentController {

    private final PostCommentService postCommentService;

    /**
     * 새로운 댓글을 생성합니다.
     *
     * @param postId 댓글을 작성할 게시글의 ID
     * @param securityUser 현재 인증된 사용자 정보
     * @param request 댓글 생성 요청 데이터
     * @return 생성된 댓글 응답 데이터
     */
    @Operation(
            summary = "댓글 생성",
            description = "특정 게시글에 새로운 댓글을 작성합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "댓글 생성 성공",
                    content = @Content(schema = @Schema(implementation = PostCommentSummaryResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 데이터"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "게시글을 찾을 수 없음"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "인증되지 않은 사용자"
            )
    })
    @PostMapping("/{postId}/comment")
    public RsData<PostCommentSummaryResponse> createComment(
            @Parameter(description = "게시글 ID", required = true, example = "1")
            @PathVariable("postId") Long postId,
            @CurrentUser SecurityUser securityUser,
            @Valid @RequestBody CreateCommentRequest request) {
        return postCommentService.createComment(postId, securityUser.getId(), request);
    }

    /**
     * 특정 댓글을 수정합니다.
     * 작성자만 수정할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다.
     *
     * @param postCommentId 수정할 댓글의 ID
     * @param securityUser 현재 인증된 사용자 정보 (작성자 확인용)
     * @param request 댓글 수정 요청 데이터
     * @return 수정된 댓글 응답 데이터
     */
    @Operation(
            summary = "댓글 수정",
            description = "기존 댓글의 내용을 수정합니다. 작성자만 수정 가능합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "댓글 수정 성공",
                    content = @Content(schema = @Schema(implementation = PostCommentSummaryResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "작성자가 아님 (권한 없음)"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "댓글을 찾을 수 없음"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 데이터"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "인증되지 않은 사용자"
            )
    })
    @PutMapping("/{postCommentId}/comment")
    public RsData<PostCommentSummaryResponse> updateComment(
            @Parameter(description = "댓글 ID", required = true, example = "1")
            @PathVariable("postCommentId") Long postCommentId,
            @CurrentUser SecurityUser securityUser,
            @Valid @RequestBody CreateCommentRequest request) {
        return postCommentService.updateComment(postCommentId, securityUser.getId(), request);
    }

    /**
     * 특정 댓글을 삭제합니다.
     * 작성자만 삭제할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다.
     *
     * @param postCommentId 삭제할 댓글의 ID
     * @param securityUser 현재 인증된 사용자 정보 (작성자 확인용)
     * @return 삭제 성공 응답 (204 No Content)
     */
    @Operation(
            summary = "댓글 삭제",
            description = "특정 댓글을 삭제합니다. 작성자만 삭제 가능합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "댓글 삭제 성공"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "작성자가 아님 (권한 없음)"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "댓글을 찾을 수 없음"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "인증되지 않은 사용자"
            )
    })
    @DeleteMapping("/{postCommentId}/comment")
    public ResponseEntity<Void> deleteComment(
            @Parameter(description = "댓글 ID", required = true, example = "1")
            @PathVariable("postCommentId") Long postCommentId,
            @CurrentUser SecurityUser securityUser) {
        return postCommentService.deleteComment(postCommentId, securityUser.getId());
    }

    /**
     * 특정 게시글의 모든 댓글을 조회합니다.
     * 최신순(createdAt DESC)으로 정렬됩니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 댓글 목록 응답 데이터
     */
    @Operation(
            summary = "댓글 목록 조회",
            description = "특정 게시글의 모든 댓글을 최신순으로 조회합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "댓글 목록 조회 성공"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "게시글을 찾을 수 없음"
            )
    })
    @GetMapping("/{postId}/comment")
    public RsData<?> getAllComment(
            @Parameter(description = "게시글 ID", required = true, example = "1")
            @PathVariable("postId") Long postId) {
        return postCommentService.getAllComment(postId);
    }

    /**
     * 특정 게시글의 최신 댓글 3개를 조회합니다.
     * 최신순(createdAt DESC)으로 정렬됩니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 최신 댓글 3개 목록 응답 데이터
     */
    @Operation(
            summary = "최신 댓글 3개 조회",
            description = "특정 게시글의 최신 댓글 3개를 최신순으로 조회합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "최신 댓글 3개 조회 성공"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "게시글을 찾을 수 없음"
            )
    })
    @GetMapping("/{postId}/comment/top3")
    public RsData<List<PostCommentSummaryResponse>> getTop3Comment(
            @Parameter(description = "게시글 ID", required = true, example = "1")
            @PathVariable("postId") Long postId) {
        List<PostCommentSummaryResponse> comments = postCommentService.getTop3PostComment(postId);
        return new RsData<>("200", "최신 댓글 3개를 조회하였습니다.", comments);
    }

    @Operation(
            summary = "내가 쓴 댓글 조회",
            description = "현재 로그인한 사용자가 작성한 모든 댓글 목록을 페이지네이션으로 조회합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = MyCommentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "인증되지 않은 사용자"
            )
    })
    @GetMapping("comment/me")
    public RsData<Page<MyCommentResponse>> getMyComments(
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "한 페이지당 출력 개수", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser SecurityUser user) {
        return postCommentService.getMyComments(user.getId(), page, size);
    }
}
