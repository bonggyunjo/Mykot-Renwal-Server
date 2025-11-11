package com.mrpd.server.domain.post.service;

import com.mrpd.server.domain.joboffer.entity.JobOffer;
import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.dto.response.PostPageResponse;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserService userService;

    @Transactional
    public RsData<CreatePostResponse> createPost(CreatePostRequest request, Long userId){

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

        return new RsData<>("201", "게시글이 생성되었습니다.", response);
    }

    @Transactional
    public RsData<PostPageResponse> getAllPosts(int page, int size){

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Post> postPage = postRepository.findAll(pageable);

        // 댓글 및 좋아요 확장시 확장 필요
        List<PostSummaryResponse> postList = postPage.getContent().stream()
                .map(post -> PostSummaryResponse.builder()
                        .id(post.getId())
                        .title(post.getTitle())
                        .author(post.getUser().getNickname())
                        .createdAt(post.getCreatedAt())
                        .build())
                .toList();

        PostPageResponse response = PostPageResponse.builder()
                .posts(postList)
                .currentPage(postPage.getNumber() + 1)
                .totalPages(postPage.getTotalPages())
                .totalElements(postPage.getTotalElements())
                .isLast(postPage.isLast())
                .build();


        return new RsData<>("200", "모든 게시글을 조회했습니다.",response);
    }

    @Transactional
    public RsData<?> getPostById(Long postId){

        Post post = findById(postId);

        PostSummaryResponse response = PostSummaryResponse.builder()
                .author(post.getUser().getNickname())
                .createdAt(post.getCreatedAt())
                .id(postId)
                .title(post.getTitle())
                .content(post.getContent())
                .build();

        return new RsData<>("200", "게시글을 조회했습니다.", response);
    }

    @Transactional
    public RsData<?> modPost(Long postId, Long userId, CreatePostRequest request){

        Post post = findById(postId);

        if(isOwner(post, userId)){
            post.setContent(request.getContent());
            post.setTitle(request.getTitle());

            CreatePostResponse response = CreatePostResponse.builder()
                    .id(postId)
                    .createdAt(post.getCreatedAt())
                    .title(post.getTitle())
                    .content(post.getContent())
                    .build();

            return new RsData<>("200", "게시글이 수정되었습니다.", response);
        }else{
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    public ResponseEntity<Void> deletePost(Long postId, Long userId){

        Post post = findById(postId);

        if(isOwner(post, userId)){
            postRepository.delete(post);
            return ResponseEntity.noContent().build();
        }else{
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }

    }

    public Post findById(Long postId){
        return postRepository.findById(postId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }

    private boolean isOwner(Post post, Long userId){
        return post.getUser().getId().equals(userId);
    }
}
