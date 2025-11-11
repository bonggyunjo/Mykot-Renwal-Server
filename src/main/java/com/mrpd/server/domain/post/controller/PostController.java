package com.mrpd.server.domain.post.controller;

import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.dto.response.PostPageResponse;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/post")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public RsData<CreatePostResponse> createPost(CreatePostRequest request, @CurrentUser SecurityUser user){

        return postService.createPost(request, user.getId());
    }

    @GetMapping
    public RsData<PostPageResponse> getAllPosts(@RequestParam(name = "page", defaultValue = "1") int page,
                                                @RequestParam(name="size", defaultValue = "10") int size){

        return postService.getAllPosts(page, size);
    }

    @GetMapping("/{postId}")
    public RsData<?> getPostById(@PathVariable("postId") Long postId){

        return postService.getPostById(postId);
    }

    @PutMapping("/{postId}")
    public RsData<?> modPost(@PathVariable("postId") Long postId, @CurrentUser SecurityUser user, CreatePostRequest request){

        return postService.modPost(postId, user.getId(), request);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable("postId") Long postId, @CurrentUser SecurityUser user){

        return postService.deletePost(postId, user.getId());
    }
}
