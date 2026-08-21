package com.mrpd.server.domain.post.controller;

import com.mrpd.server.domain.friends.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.friends.service.BenefitPartnerService;
import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.dto.response.BestItemResponse;
import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.dto.response.PostPageResponse;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.entity.PostCategory;
import com.mrpd.server.domain.post.service.PostService;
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
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 게시글(Post) 관련 API를 제공하는 컨트롤러 게시글의 생성, 조회, 수정, 삭제 기능을 처리합니다. 게시글에는 내용, 카테고리와 함께 이미지 및 동영상 파일을 첨부할 수
 * 있습니다.
 *
 * @author MRPD Team
 * @version 1.1.0
 */
@Tag(name = "게시글", description = "게시글 관리 API")
@RestController
@RequestMapping("/api/v1/post")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final BenefitPartnerService benefitPartnerService;

    /**
     * 새로운 게시글을 생성합니다. 내용, 카테고리와 함께 이미지 및 동영상 파일을 첨부할 수 있습니다.
     *
     * @param content 내용
     * @param category 카테고리 (선택사항: QNA, DAILY, INFO, REVIEW)
     * @param images 이미지 파일 목록 (선택사항)
     * @param videos 동영상 파일 목록 (선택사항)
     * @param user 현재 인증된 사용자 정보
     * @return 생성된 게시글 응답 데이터 (이미지/동영상 URL 포함)
     */
    @Operation(
            summary = "게시글 생성",
            description = "새로운 게시글을 등록합니다. 제목, 내용, 카테고리와 함께 이미지 및 동영상 파일을 첨부할 수 있습니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "게시글 생성 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                CreatePostResponse.class))),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
                @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<CreatePostResponse> createPost(
            @Valid @RequestPart("request") CreatePostRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
            @CurrentUser SecurityUser user) {

        request.setImages(images);
        request.setVideos(videos);

        return postService.createPost(request, user.getId());
    }

    /**
     * 등록된 모든 게시글을 페이지네이션 및 카테고리별로 조회합니다.
     *
     * @param page 페이지 번호 (기본값: 1)
     * @param size 페이지당 게시글 수 (기본값: 10)
     * @param keyword 검색 키워드 (내용)
     * @param category 필터링할 카테고리 (선택사항)
     * @return 게시글 목록 및 페이지네이션 정보
     */
    @Operation(
            summary = "게시글 목록 조회",
            description = "등록된 게시글을 페이지네이션으로 조회하며, 키워드 검색 및 카테고리별 필터링이 가능합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "게시글 목록 조회 성공",
                        content =
                                @Content(schema = @Schema(implementation = PostPageResponse.class)))
            })
    @GetMapping
    public RsData<PostPageResponse> getAllPosts(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @Parameter(description = "검색 키워드 (내용)", required = false)
                    @RequestParam(name = "keyword", required = false)
                    String keyword,
            @Parameter(description = "필터링할 카테고리", required = false)
                    @RequestParam(name = "category", required = false)
                    PostCategory category,
            @CurrentUser SecurityUser securityUser) {

        Long currentUserId = (securityUser != null) ? securityUser.getId() : null;

        return postService.getAllPosts(page, size, currentUserId, keyword, category);
    }

    /**
     * 특정 게시글의 상세 내용을 조회합니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 게시글 상세 응답 데이터
     */
    @Operation(summary = "게시글 상세 조회", description = "특정 게시글의 상세 내용을 조회합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "게시글 조회 성공"),
                @ApiResponse(responseCode = "404", description = "게시글을 찾을 수 없음")
            })
    @GetMapping("/{postId}")
    public RsData<?> getPostById(
            @Parameter(description = "게시글 ID", required = true, example = "1")
                    @PathVariable("postId")
                    Long postId,
            @CurrentUser SecurityUser user) {

        Long userId = (user != null) ? user.getId() : null;

        return postService.getPostById(postId, userId);
    }

    /**
     * 특정 게시글을 수정합니다. 작성자만 수정할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다. 이미지 및 동영상 파일도 함께 수정할 수
     * 있으며, 기존 파일은 자동으로 삭제됩니다.
     *
     * @param postId 수정할 게시글의 ID
     * @param content 게시글 내용
     * @param category 새 카테고리 (선택사항)
     * @param images 새 이미지 파일 목록 (선택사항, 기존 이미지는 삭제됨)
     * @param videos 새 동영상 파일 목록 (선택사항, 기존 동영상은 삭제됨)
     * @param user 현재 인증된 사용자 정보 (작성자 확인용)
     * @return 수정된 게시글 응답 데이터 (이미지/동영상 URL 포함)
     */
    @Operation(
            summary = "게시글 수정",
            description =
                    "기존 게시글의 내용을 수정합니다. 작성자만 수정 가능합니다. 카테고리 변경이 가능하며, 이미지 및 동영상 파일 수정 시 기존 파일은 자동으로 삭제됩니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "게시글 수정 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                CreatePostResponse.class))),
                @ApiResponse(responseCode = "403", description = "작성자가 아님 (권한 없음)"),
                @ApiResponse(responseCode = "404", description = "게시글을 찾을 수 없음"),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
                @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @PutMapping(value = "/{postId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> modPost(
            @PathVariable("postId") Long postId,
            @Valid @RequestPart("request") CreatePostRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
            @CurrentUser SecurityUser user) {

        request.setImages(images);
        request.setVideos(videos);

        return postService.modPost(postId, user.getId(), request);
    }

    /**
     * 특정 게시글을 삭제합니다. 작성자만 삭제할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다.
     *
     * @param postId 삭제할 게시글의 ID
     * @param user 현재 인증된 사용자 정보 (작성자 확인용)
     * @return 삭제 성공 응답 (204 No Content)
     */
    @Operation(summary = "게시글 삭제", description = "특정 게시글을 삭제합니다. 작성자만 삭제 가능합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "204", description = "게시글 삭제 성공"),
                @ApiResponse(responseCode = "403", description = "작성자가 아님 (권한 없음)"),
                @ApiResponse(responseCode = "404", description = "게시글을 찾을 수 없음"),
                @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(
            @Parameter(description = "게시글 ID", required = true, example = "1")
                    @PathVariable("postId")
                    Long postId,
            @CurrentUser SecurityUser user) {
        String role =
                user.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(auth -> auth.equals("ROLE_ADMIN") || auth.equals("ADMIN"))
                        .findFirst()
                        .orElse("USER");
        return postService.deletePost(postId, user.getId(), role);
    }

    @Operation(summary = "인기 게시글 조회", description = "조회수나 좋아요가 높은 상위 인기 게시글 목록을 조회합니다.")
    @GetMapping("/popular")
    public RsData<List<PostSummaryResponse>> getPopularPosts(@CurrentUser SecurityUser user) {
        Long currentUserId = (user != null) ? user.getId() : null;
        return postService.getPopularPosts(currentUserId);
    }

    @Operation(summary = "내가 쓴 글 조회", description = "로그인한 사용자가 작성한 게시글 목록을 조회합니다.")
    @GetMapping("/me")
    public RsData<PostPageResponse> getMyPosts(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @CurrentUser SecurityUser user) {

        return postService.getMyPosts(page, size, user.getId());
    }

    @Operation(summary = "좋아요 한 글 조회", description = "사용자가 좋아요를 누른 게시글 목록을 조회합니다.")
    @GetMapping("/like/me")
    public RsData<PostPageResponse> getLikedPosts(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @CurrentUser SecurityUser user) {
        return postService.getLikedPosts(page, size, user.getId());
    }

    @Operation(
            summary = "이달의 베스트 조회",
            description = "이번 달 작성된 리뷰의 별점을 기준으로 상위 3개의 매장, 루트 또는 메이트를 조회합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "베스트 항목 조회 성공"),
                @ApiResponse(responseCode = "400", description = "잘못된 타입 파라미터")
            })
    @GetMapping("/monthly-best")
    public RsData<List<BestItemResponse>> getMonthlyBest(
            @Parameter(
                            description = "조회 타입 (PARTNER, ROUTE, MATE)",
                            required = true,
                            example = "PARTNER")
                    @RequestParam(name = "type")
                    String type) {
        if (!List.of("PARTNER", "ROUTE", "MATE").contains(type.toUpperCase())) {
            return new RsData<>("400", "올바르지 않은 타입입니다. (PARTNER, ROUTE, MATE 중 입력)", null);
        }

        return postService.getMonthlyBest(type);
    }

    @Operation(summary = "최신 공지사항 조회", description = "카테고리가 NOTICE인 게시글 중 가장 최근의 1개를 조회합니다.")
    @GetMapping("/notice/latest")
    public RsData<PostSummaryResponse> getLatestNotice() {
        return postService.getLatestNotice();
    }

    @GetMapping("/friends/promoted/latest")
    public RsData<BenefitPartnerDetailResponse> getPromotedPartner() {
        return benefitPartnerService.getRandomPromotedFriends();
    }

    @Operation(summary = "사이트맵용 게시글 목록 조회", description = "SEO를 위한 게시글 ID 목록을 조회합니다.")
    @GetMapping("/sitemap")
    public RsData<List<CreatePostResponse.SitemapDto>> getPostsForSitemap() {
        List<CreatePostResponse.SitemapDto> response = postService.getSitemapPostList();
        return new RsData<>("200", "게시글 사이트맵 데이터 조회 성공", response);
    }
}
