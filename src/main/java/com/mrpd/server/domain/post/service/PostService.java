package com.mrpd.server.domain.post.service;

import com.mrpd.server.domain.bookmark.repository.BookMarkRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.dto.response.PostPageResponse;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postcomment.service.PostCommentService;
import com.mrpd.server.domain.postlike.repository.PostLikeRepository;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 게시글(Post) 관련 비즈니스 로직을 처리하는 서비스 클래스
 * 게시글의 생성, 조회, 수정, 삭제 기능을 제공합니다.
 * 이미지 및 동영상 파일의 저장, 삭제, URL 변환 기능을 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserService userService;
    private final PostCommentService postCommentService;
    private final FileStorageService fileStorageService;
    private final BookMarkRepository bookMarkRepository;
    private final PostLikeRepository postLikeRepository;

    // 욕설 필터링 단어 목록 (ProfanityValidator와 동일하게 유지)
    private static final List<String> PROFANITY_WORDS = Arrays.asList(
            "fuck", "shit", "ㅅㅂ", "ㅂㅅ", "ㄲㅈ", "개새끼", "좆", "븅신",
            "미친", "자살", "ㅈㅇ", "ㄱㅅ", "보지", "섹스", "야동", "AV",
            "김치녀", "한남충", "틀딱", "장애인", "흑인", "게이",
            "바카라", "토토", "먹튀", "카지노", "대마", "성매매"
    );

    /**
     * 새로운 게시글을 생성합니다.
     * 이미지 및 동영상 파일을 저장하고, DB 저장 실패 시 파일을 자동으로 삭제합니다.
     * 서비스 레벨에서도 욕설 검증을 수행하여 이중 검증을 합니다.
     *
     * @param request 게시글 생성 요청 데이터 (제목, 내용, 이미지, 동영상)
     * @param userId 게시글을 작성할 사용자의 ID
     * @return 생성된 게시글 응답 데이터 (201 상태 코드, 이미지/동영상 URL 포함)
     * @throws BusinessLogicException 파일 저장 실패, 욕설 검증 실패 또는 DB 저장 실패 시
     */
    @Transactional
    public RsData<CreatePostResponse> createPost(CreatePostRequest request, Long userId){
        // 서비스 레벨에서 욕설 검증 (이중 검증)
        validateProfanity(request.getTitle(), "제목");
        validateProfanity(request.getContent(), "내용");

        // 파일 저장 (실패 시 예외 발생)
        List<String> imagePaths = fileStorageService.saveImages(request.getImages());
        List<String> videoPaths = fileStorageService.saveVideos(request.getVideos());

        try {
            Post saved = postRepository.save(Post.builder()
                    .user(userService.findById(userId))
                    .title(request.getTitle())
                    .content(request.getContent())
                    .imagePaths(imagePaths != null ? imagePaths : new ArrayList<>())
                    .videoPaths(videoPaths != null ? videoPaths : new ArrayList<>())
                    .build());

            CreatePostResponse response = CreatePostResponse.builder()
                    .content(saved.getContent())
                    .title(saved.getTitle())
                    .id(saved.getId())
                    .createdAt(saved.getCreatedAt())
                    .imageUrls(fileStorageService.getImageUrls(saved.getImagePaths()))
                    .videoUrls(fileStorageService.getVideoUrls(saved.getVideoPaths()))
                    .build();

            return new RsData<>("201", "게시글이 생성되었습니다.", response);

        } catch (BusinessLogicException e) {
            // 비즈니스 로직 예외 발생 시 파일 삭제
            log.warn("게시글 생성 중 비즈니스 로직 예외 발생: {}, 파일 삭제 수행", e.getMessage());
            fileStorageService.deleteImages(imagePaths);
            fileStorageService.deleteVideos(videoPaths);
            throw e;
        } catch (Exception e) {
            // 기타 예외 발생 시 파일 삭제
            log.error("게시글 생성 중 예외 발생: {}, 파일 삭제 수행", e.getMessage(), e);
            fileStorageService.deleteImages(imagePaths);
            fileStorageService.deleteVideos(videoPaths);
            throw e;
        }
    }

    /**
     * 등록된 모든 게시글을 페이지네이션으로 조회합니다.
     * 최신순(createdAt DESC)으로 정렬되며, 각 게시글의 이미지/동영상 URL이 포함됩니다.
     *
     * @param page 페이지 번호 (1부터 시작)
     * @param size 페이지당 게시글 수
     * @return 게시글 목록 및 페이지네이션 정보 (200 상태 코드, 이미지/동영상 URL 포함)
     */
    /**
     * 등록된 모든 게시글(또는 검색된 게시글)을 페이지네이션으로 조회합니다.
     */
    @Transactional
    public RsData<PostPageResponse> getAllPosts(int page, int size, Long currentUserId, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Post> postPage;

        if (keyword != null && !keyword.trim().isEmpty()) {
            postPage = postRepository.findByTitleContainingOrContentContaining(keyword, keyword, pageable);
        } else {
            postPage = postRepository.findAll(pageable);
        }

        List<PostSummaryResponse> postList = postPage.getContent().stream()
                .map(post -> {
                    boolean isBookmarked = false;
                    boolean isLiked = false;

                    // [추가] 해당 게시글의 활성화된 좋아요 총 개수 조회
                    long likeCount = postLikeRepository.countByPostIdAndIsActiveTrue(post.getId());

                    if (currentUserId != null) {
                        isBookmarked = bookMarkRepository.existsByPostIdAndUserIdAndIsActiveTrue(post.getId(), currentUserId);
                        isLiked = postLikeRepository.existsByPostIdAndUserIdAndIsActiveTrue(post.getId(), currentUserId);
                    }

                    return PostSummaryResponse.builder()
                            .id(post.getId())
                            .title(post.getTitle())
                            .author(post.getUser().getNickname())
                            .createdAt(post.getCreatedAt())
                            .content(post.getContent())
                            .recentComments(postCommentService.getTop3PostComment(post.getId()))
                            .imageUrls(fileStorageService.getImageUrls(post.getImagePaths()))
                            .videoUrls(fileStorageService.getVideoUrls(post.getVideoPaths()))
                            .isBookmarked(isBookmarked)
                            .isLiked(isLiked)
                            .viewCount(post.getViewCount())
                            .likeCount(likeCount)
                            .build();
                })
                .toList();

        PostPageResponse response = PostPageResponse.builder()
                .posts(postList)
                .currentPage(postPage.getNumber() + 1)
                .totalPages(postPage.getTotalPages())
                .totalElements(postPage.getTotalElements())
                .isFirst(postPage.isFirst())
                .isLast(postPage.isLast())
                .build();

        return new RsData<>("200", keyword != null ? "검색 결과를 조회했습니다." : "모든 게시글을 조회했습니다.", response);
    }

    /**
     * 특정 게시글의 상세 내용을 조회합니다.
     * 이미지 및 동영상 URL이 포함됩니다.
     *
     * @param postId 조회할 게시글의 ID
     * @return 게시글 상세 응답 데이터 (200 상태 코드, 이미지/동영상 URL 포함)
     * @throws BusinessLogicException 게시글을 찾을 수 없는 경우
     */
    @Transactional
    public RsData<?> getPostById(Long postId, Long currentUserId) {
        Post post = findById(postId);
        post.incrementViewCount();

        boolean isBookmarked = false;
        boolean isLiked = false;

        long likeCount = postLikeRepository.countByPostIdAndIsActiveTrue(postId);

        if (currentUserId != null) {
            isBookmarked = bookMarkRepository.existsByPostIdAndUserIdAndIsActiveTrue(postId, currentUserId);
            isLiked = postLikeRepository.existsByPostIdAndUserIdAndIsActiveTrue(postId, currentUserId);
        }

        PostSummaryResponse response = PostSummaryResponse.builder()
                .author(post.getUser().getNickname())
                .createdAt(post.getCreatedAt())
                .id(postId)
                .title(post.getTitle())
                .content(post.getContent())
                .imageUrls(fileStorageService.getImageUrls(post.getImagePaths()))
                .videoUrls(fileStorageService.getVideoUrls(post.getVideoPaths()))
                .isBookmarked(isBookmarked)
                .isLiked(isLiked)
                .likeCount(likeCount)
                .build();

        return new RsData<>("200", "게시글을 조회했습니다.", response);
    }

    @Transactional
    public RsData<List<PostSummaryResponse>> getPopularPosts() {
        List<Post> popularPosts = postRepository.findRealTimePopularPosts();

        return new RsData<>("200", "인기글 조회 성공",
                popularPosts.stream()
                        .limit(5)
                        .map(post -> {
                            long likeCount = postLikeRepository.countByPostIdAndIsActiveTrue(post.getId());

                            return PostSummaryResponse.builder()
                                    .id(post.getId())
                                    .title(post.getTitle())
                                    .likeCount(likeCount)
                                    .viewCount(post.getViewCount())
                                    .author(post.getUser() != null ? post.getUser().getNickname() : "알 수 없음")
                                    .createdAt(post.getCreatedAt())
                                    .build();
                        })
                        .toList()
        );
    }
    /**
     * 특정 게시글을 수정합니다.
     * 작성자만 수정할 수 있으며, 작성자가 아닌 경우 예외가 발생합니다.
     * 새 파일을 먼저 저장한 후 DB를 업데이트하고, 기존 파일을 삭제합니다.
     * DB 저장 실패 시 새로 저장한 파일을 자동으로 삭제합니다.
     *
     * @param postId 수정할 게시글의 ID
     * @param userId 요청한 사용자의 ID (작성자 확인용)
     * @param request 게시글 수정 요청 데이터 (제목, 내용, 새 이미지, 새 동영상)
     * @return 수정된 게시글 응답 데이터 (200 상태 코드, 이미지/동영상 URL 포함)
     * @throws BusinessLogicException 게시글을 찾을 수 없거나 작성자가 아닌 경우
     */
    @Transactional
    public RsData<?> modPost(Long postId, Long userId, CreatePostRequest request){
        Post post = findById(postId);

        if(!isOwner(post, userId)){
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }

        // 1. 새 파일 먼저 저장 (실패 시 예외 발생)
        List<String> newImagePaths = fileStorageService.saveImages(request.getImages());
        List<String> newVideoPaths = fileStorageService.saveVideos(request.getVideos());

        try {
            // 2. 기존 파일 경로 백업
            List<String> oldImagePaths = new ArrayList<>(post.getImagePaths());
            List<String> oldVideoPaths = new ArrayList<>(post.getVideoPaths());

            // 3. 엔티티 업데이트
            post.setContent(request.getContent());
            post.setTitle(request.getTitle());
            post.setImagePaths(newImagePaths);
            post.setVideoPaths(newVideoPaths);

            // 4. 기존 파일 삭제 (DB 저장 성공 후)
            fileStorageService.deleteImages(oldImagePaths);
            fileStorageService.deleteVideos(oldVideoPaths);

            CreatePostResponse response = CreatePostResponse.builder()
                    .id(postId)
                    .createdAt(post.getCreatedAt())
                    .title(post.getTitle())
                    .content(post.getContent())
                    .imageUrls(fileStorageService.getImageUrls(post.getImagePaths()))
                    .videoUrls(fileStorageService.getVideoUrls(post.getVideoPaths()))
                    .build();

            return new RsData<>("200", "게시글이 수정되었습니다.", response);

        } catch (Exception e) {
            // DB 저장 실패 시 새로 저장한 파일 삭제 (롤백)
            fileStorageService.deleteImages(newImagePaths);
            fileStorageService.deleteVideos(newVideoPaths);
            throw e;
        }
    }

    /**
     * 특정 게시글을 삭제합니다.
     * 작성자만 삭제할 수 있으며, 작성자가 아닌 경우 예외가 발생합니다.
     * 게시글 삭제 시 첨부된 모든 이미지 및 동영상 파일도 함께 삭제됩니다.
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
            // 파일 삭제
            fileStorageService.deleteImages(post.getImagePaths());
            fileStorageService.deleteVideos(post.getVideoPaths());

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

    /**
     * 욕설 검증을 수행합니다.
     *
     * @param text 검증할 텍스트
     * @param fieldName 필드 이름 (에러 메시지용)
     * @throws BusinessLogicException 욕설이 포함된 경우
     */
    private void validateProfanity(String text, String fieldName) {
        if (text == null || text.isEmpty()) {
            return;
        }

        String lowerText = text.toLowerCase();
        for (String profanity : PROFANITY_WORDS) {
            if (lowerText.contains(profanity.toLowerCase())) {
                throw new BusinessLogicException(ExceptionCode.PROFANITY_DETECTED);
            }
        }
    }
}