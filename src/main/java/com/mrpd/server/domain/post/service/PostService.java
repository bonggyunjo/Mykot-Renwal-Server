package com.mrpd.server.domain.post.service;

import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.dto.response.PostPageResponse;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postcomment.service.PostCommentService;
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

/**
 * 게시글(Post) 관련 비즈니스 로직을 처리하는 서비스 클래스
 * 게시글의 생성, 조회, 수정, 삭제 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserService userService;
    private final PostCommentService postCommentService;

    /**
     * 새로운 게시글을 생성합니다.
     *
     * @param request 게시글 생성 요청 데이터
     * @param userId 게시글을 작성할 사용자의 ID
     * @return 생성된 게시글 응답 데이터 (201 상태 코드)
     */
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

    /**
     * 등록된 모든 게시글을 페이지네이션으로 조회합니다.
     * 최신순(createdAt DESC)으로 정렬됩니다.
     *
     * @param page 페이지 번호 (1부터 시작)
     * @param size 페이지당 게시글 수
     * @return 게시글 목록 및 페이지네이션 정보 (200 상태 코드)
     */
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
                        .recentComments(postCommentService.getTop3PostComment(post.getId()))
                        .build())
                .toList();

        PostPageResponse response = PostPageResponse.builder()
                .posts(postList)
                .currentPage(postPage.getNumber() + 1)
                .totalPages(postPage.getTotalPages())
                .totalElements(postPage.getTotalElements())
                .isFirst(postPage.isFirst())
                .isLast(postPage.isLast())
                .build();

        return new RsData<>("200", "모든 게시글을 조회했습니다.",response);
    }

    /**
     * 특정 게시글의 상세 내용을 조회합니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 게시글 상세 응답 데이터 (200 상태 코드)
     * @throws BusinessLogicException 게시글을 찾을 수 없는 경우
     */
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

    /**
     * 특정 게시글을 수정합니다.
     * 작성자만 수정할 수 있으며, 작성자가 아닌 경우 예외가 발생합니다.
     *
     * @param postId 수정할 게시글의 ID
     * @param userId 요청한 사용자의 ID (작성자 확인용)
     * @param request 게시글 수정 요청 데이터
     * @return 수정된 게시글 응답 데이터 (200 상태 코드)
     * @throws BusinessLogicException 게시글을 찾을 수 없거나 작성자가 아닌 경우
     */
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

    /**
     * 특정 게시글을 삭제합니다.
     * 작성자만 삭제할 수 있으며, 작성자가 아닌 경우 예외가 발생합니다.
     *
     * @param postId 삭제할 게시글의 ID
     * @param userId 요청한 사용자의 ID (작성자 확인용)
     * @return 삭제 성공 응답 (204 No Content)
     * @throws BusinessLogicException 게시글을 찾을 수 없거나 작성자가 아닌 경우
     */
    @Transactional
    public ResponseEntity<Void> deletePost(Long postId, Long userId){
        Post post = findById(postId);

        if(isOwner(post, userId)){
            postRepository.delete(post);
            return ResponseEntity.noContent().build();
        }else{
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    /**
     * ID로 게시글을 조회합니다. 조회 실패 시 예외를 발생시킵니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 조회된 게시글 엔티티
     * @throws BusinessLogicException 게시글을 찾을 수 없는 경우
     */
    public Post findById(Long postId){
        return postRepository.findById(postId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }

    /**
     * 게시글의 작성자인지 확인합니다.
     *
     * @param post 확인할 게시글 엔티티
     * @param userId 확인할 사용자의 ID
     * @return 작성자이면 true, 아니면 false
     */
    private boolean isOwner(Post post, Long userId){
        return post.getUser().getId().equals(userId);
    }
}
