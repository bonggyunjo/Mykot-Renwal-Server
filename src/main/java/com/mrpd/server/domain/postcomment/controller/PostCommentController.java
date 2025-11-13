package com.mrpd.server.domain.postcomment.controller;

import com.mrpd.server.domain.postcomment.dto.request.CreateCommentRequest;
import com.mrpd.server.domain.postcomment.dto.response.PostCommentSummaryResponse;
import com.mrpd.server.domain.postcomment.service.PostCommentService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 게시글 댓글(PostComment) 관련 API를 제공하는 컨트롤러
 * 게시글 댓글의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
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
    @PostMapping("/{postId}/comment")
    public RsData<PostCommentSummaryResponse> createComment(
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
    @PutMapping("/{postCommentId}/comment")
    public RsData<PostCommentSummaryResponse> updateComment(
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
    @DeleteMapping("/{postCommentId}/comment")
    public ResponseEntity<Void> deleteComment(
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
    @GetMapping("/{postId}/comment")
    public RsData<?> getAllComment(@PathVariable("postId") Long postId) {
        return postCommentService.getAllComment(postId);
    }
}
