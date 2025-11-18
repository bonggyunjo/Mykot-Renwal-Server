package com.mrpd.server.domain.post.controller;

import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.dto.response.PostPageResponse;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 게시글(Post) 관련 API를 제공하는 컨트롤러
 * 게시글의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 * 게시글에는 제목, 내용과 함께 이미지 및 동영상 파일을 첨부할 수 있습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/post")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    /**
     * 새로운 게시글을 생성합니다.
     * 제목, 내용과 함께 이미지 및 동영상 파일을 첨부할 수 있습니다.
     *
     * @param title 게시글 제목
     * @param content 게시글 내용
     * @param images 이미지 파일 목록 (선택사항)
     * @param videos 동영상 파일 목록 (선택사항)
     * @param user 현재 인증된 사용자 정보
     * @return 생성된 게시글 응답 데이터 (이미지/동영상 URL 포함)
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<CreatePostResponse> createPost(
            @RequestPart("title") @NotBlank String title,
            @RequestPart("content") @NotBlank String content,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
            @CurrentUser SecurityUser user) {

        CreatePostRequest request = new CreatePostRequest();
        request.setTitle(title);
        request.setContent(content);
        request.setImages(images);
        request.setVideos(videos);

        return postService.createPost(request, user.getId());
    }

    /**
     * 등록된 모든 게시글을 페이지네이션으로 조회합니다.
     *
     * @param page 페이지 번호 (기본값: 1)
     * @param size 페이지당 게시글 수 (기본값: 10)
     * @return 게시글 목록 및 페이지네이션 정보
     */
    @GetMapping
    public RsData<PostPageResponse> getAllPosts(@RequestParam(name = "page", defaultValue = "1") int page,
                                                @RequestParam(name="size", defaultValue = "10") int size){
        return postService.getAllPosts(page, size);
    }

    /**
     * 특정 게시글의 상세 내용을 조회합니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 게시글 상세 응답 데이터
     */
    @GetMapping("/{postId}")
    public RsData<?> getPostById(@PathVariable("postId") Long postId){
        return postService.getPostById(postId);
    }

    /**
     * 특정 게시글을 수정합니다.
     * 작성자만 수정할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다.
     * 이미지 및 동영상 파일도 함께 수정할 수 있으며, 기존 파일은 자동으로 삭제됩니다.
     *
     * @param postId 수정할 게시글의 ID
     * @param title 게시글 제목
     * @param content 게시글 내용
     * @param images 새 이미지 파일 목록 (선택사항, 기존 이미지는 삭제됨)
     * @param videos 새 동영상 파일 목록 (선택사항, 기존 동영상은 삭제됨)
     * @param user 현재 인증된 사용자 정보 (작성자 확인용)
     * @return 수정된 게시글 응답 데이터 (이미지/동영상 URL 포함)
     */
    @PutMapping(value = "/{postId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> modPost(
            @PathVariable("postId") Long postId,
            @RequestPart("title") @NotBlank String title,
            @RequestPart("content") @NotBlank String content,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
            @CurrentUser SecurityUser user) {

        CreatePostRequest request = new CreatePostRequest();
        request.setTitle(title);
        request.setContent(content);
        request.setImages(images);
        request.setVideos(videos);

        return postService.modPost(postId, user.getId(), request);
    }

    /**
     * 특정 게시글을 삭제합니다.
     * 작성자만 삭제할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다.
     *
     * @param postId 삭제할 게시글의 ID
     * @param user 현재 인증된 사용자 정보 (작성자 확인용)
     * @return 삭제 성공 응답 (204 No Content)
     */
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable("postId") Long postId, @CurrentUser SecurityUser user){
        return postService.deletePost(postId, user.getId());
    }
}
