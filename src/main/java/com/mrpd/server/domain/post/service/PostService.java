package com.mrpd.server.domain.post.service;

import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserService userService;

    @Transactional
    public RsData<?> createPost(CreatePostRequest request, Long userId){

        Post saved = postRepository.save(Post.builder()
                        .user(userService.findById(userId))
                        .title(request.getTitle())
                        .content(request.getContent())
                .build());

        CreatePostResponse response = CreatePostResponse.builder()
                .content(saved.getContent())
                .title(saved.getTitle())
                .id(saved.getId())
                .createdAt(saved.getCreatedAt())
                .build();

        return new RsData<>("200", "게시글이 생성되었습니다.", response);
    }

}
