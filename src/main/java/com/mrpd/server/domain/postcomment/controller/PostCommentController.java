package com.mrpd.server.domain.postcomment.controller;

import com.mrpd.server.domain.postcomment.dto.request.CreateCommentRequest;
import com.mrpd.server.domain.postcomment.dto.response.PostCommentSummaryResponse;
import com.mrpd.server.domain.postcomment.service.PostCommentService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/post/comment")
@RequiredArgsConstructor
public class PostCommentController {

    private final PostCommentService postCommentService;

    @PostMapping("/{postId}")
    public RsData<PostCommentSummaryResponse> createComment(@PathVariable("postId") Long postId, @CurrentUser SecurityUser securityUser, @RequestBody CreateCommentRequest request){

        return postCommentService.createComment(postId, securityUser.getId(), request);
    }

    @PutMapping("/{postCommentId}")
    public RsData<PostCommentSummaryResponse> updateComment(@PathVariable("postCommentId") Long postCommentId, @CurrentUser SecurityUser securityUser, @RequestBody CreateCommentRequest request){

        return postCommentService.updateComment(postCommentId, securityUser.getId(), request);
    }

    @DeleteMapping("/{postCommentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable("postCommentId") Long postCommentId, @CurrentUser SecurityUser securityUser){

        return postCommentService.deleteComment(postCommentId, securityUser.getId());
    }

    @GetMapping("/{postId}")
    public RsData<?> getAllComment(@PathVariable("postId") Long postId){

        return postCommentService.getAllComment(postId);
    }
}
