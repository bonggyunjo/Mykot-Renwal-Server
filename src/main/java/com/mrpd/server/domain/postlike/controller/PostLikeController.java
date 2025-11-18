package com.mrpd.server.domain.postlike.controller;

import com.mrpd.server.domain.postlike.service.PostLikeService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/post")
@RequiredArgsConstructor
public class PostLikeController {

    private final PostLikeService postLikeService;

    @PostMapping("/{postId}/like")
    public RsData<?> toggleLike(@PathVariable("postId") Long postId, @CurrentUser SecurityUser user) {
        return postLikeService.toggleLike(postId, user.getId());
    }

}
