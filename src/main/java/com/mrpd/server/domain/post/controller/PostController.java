package com.mrpd.server.domain.post.controller;

import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/post")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public RsData<?> craetePost(CreatePostRequest request, @CurrentUser SecurityUser user){

        return postService.createPost(request, user.getId());
    }

    @GetMapping
    public RsData<?> getAllPosts(@RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name="size", defaultValue = "10") int size){

        return postService.getAllPosts(page, size);
    }

}
