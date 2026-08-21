package com.mrpd.server.domain.post.service;

import com.mrpd.server.domain.bookmark.repository.BookMarkRepository;
import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.friends.repository.BenefitPartnerRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.notification.service.NotificationService;
import com.mrpd.server.domain.post.dto.request.CreatePostRequest;
import com.mrpd.server.domain.post.dto.response.BestItemResponse;
import com.mrpd.server.domain.post.dto.response.CreatePostResponse;
import com.mrpd.server.domain.post.dto.response.PostPageResponse;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.entity.PostCategory;
import com.mrpd.server.domain.post.entity.PostViewHistory;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.post.repository.PostViewHistoryRepository;
import com.mrpd.server.domain.postcomment.repository.PostCommentRepository;
import com.mrpd.server.domain.postcomment.service.PostCommentService;
import com.mrpd.server.domain.postlike.repository.PostLikeRepository;
import com.mrpd.server.domain.search.entity.IntegratedSearch;
import com.mrpd.server.domain.search.repository.IntegratedSearchRepository;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.notification.DomainType;
import com.mrpd.server.global.rsdata.RsData;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 게시글(Post) 관련 비즈니스 로직을 처리하는 서비스 클래스 */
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
    private final PostViewHistoryRepository postViewHistoryRepository;
    private final BenefitPartnerRepository benefitPartnerRepository;
    private final SupporterRepository supporterRepository;
    private final RouteRepository routeRepository;
    private final IntegratedSearchRepository integratedSearchRepository;
    private final NotificationService notificationService;
    private final PostCommentRepository postCommentRepository;

    private static final List<String> PROFANITY_WORDS =
            Arrays.asList(
                    "fuck", "shit", "ㅅㅂ", "ㅂㅅ", "ㄲㅈ", "개새끼", "좆", "븅신", "미친", "자살", "ㅈㅇ", "ㄱㅅ",
                    "보지", "섹스", "야동", "AV", "김치녀", "한남충", "틀딱", "장애인", "흑인", "게이", "바카라", "토토",
                    "먹튀", "카지노", "대마", "성매매");

    /** 새로운 게시글을 생성합니다. (카테고리 제거 및 null 허용 로직) */
    @Transactional
    public RsData<CreatePostResponse> createPost(CreatePostRequest request, Long userId) {
        validateProfanity(request.getContent(), "내용");

        User user = userService.findById(userId);
        if (PostCategory.NOTICE.equals(request.getCategory())) {
            boolean isAdmin =
                    user.getRoles().stream()
                            .anyMatch(
                                    role ->
                                            role.name().equals("ADMIN")
                                                    || role.name().equals("ROLE_ADMIN"));

            if (!isAdmin) {
                throw new BusinessLogicException(ExceptionCode.NOT_ADMIN);
            }
        }

        List<String> imagePaths = fileStorageService.saveImages(request.getImages());
        List<String> videoPaths = fileStorageService.saveVideos(request.getVideos());

        PostCategory category;
        if (request.getFriendsId() != null
                || request.getMateId() != null
                || request.getRouteId() != null) {
            category = PostCategory.REVIEW;
        } else {
            category =
                    (request.getCategory() != null)
                            ? request.getCategory()
                            : PostCategory.UNDEFINED;
        }

        boolean isShared = request.getShared() != null ? request.getShared() : false;
        if (category != PostCategory.REVIEW) {
            isShared = true;
        }

        if (userId == null) {
            throw new BusinessLogicException(ExceptionCode.UNAUTHORIZED_USER);
        }

        try {
            Post saved =
                    postRepository.save(
                            Post.builder()
                                    .user(userService.findById(userId))
                                    .content(request.getContent())
                                    .category(category)
                                    .rating(request.getRating())
                                    .friendsId(request.getFriendsId())
                                    .isShared(isShared)
                                    .imagePaths(imagePaths != null ? imagePaths : new ArrayList<>())
                                    .videoPaths(videoPaths != null ? videoPaths : new ArrayList<>())
                                    .selectedKeywords(request.getSelectedKeywords())
                                    .routeId(request.getRouteId())
                                    .mateId(request.getMateId())
                                    .tags(request.getTags())
                                    .build());

            integratedSearchRepository.save(IntegratedSearch.from(saved));

            CreatePostResponse response =
                    CreatePostResponse.builder()
                            .content(saved.getContent())
                            .id(saved.getId())
                            .createdAt(saved.getCreatedAt())
                            .rating(saved.getRating())
                            .friendsId(saved.getFriendsId())
                            .routeId(saved.getRouteId())
                            .mateId(saved.getMateId())
                            .imageUrls(fileStorageService.getImageUrls(saved.getImagePaths()))
                            .videoUrls(fileStorageService.getVideoUrls(saved.getVideoPaths()))
                            .build();

            return new RsData<>("201", "게시글이 생성되었습니다.", response);

        } catch (Exception e) {
            log.error("게시글 생성 중 예외 발생: {}, 파일 삭제 수행", e.getMessage(), e);
            fileStorageService.deleteImages(imagePaths);
            fileStorageService.deleteVideos(videoPaths);
            throw e;
        }
    }

    /** 등록된 모든 게시글을 페이지네이션 및 카테고리별로 조회합니다. */
    @Transactional(readOnly = true)
    public RsData<PostPageResponse> getAllPosts(
            int page, int size, Long currentUserId, String keyword, PostCategory category) {

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());

        Page<Post> postPage;

        if (keyword != null && !keyword.trim().isEmpty()) {
            postPage =
                    postRepository.findByCategoryAndKeyword(
                            category, keyword, currentUserId, pageable);
        } else {
            if (category != null) {
                postPage = postRepository.findByCategory(category, currentUserId, pageable);
            } else {
                postPage = postRepository.findAllCommunityPosts(currentUserId, pageable);
            }
        }

        List<PostSummaryResponse> postList =
                postPage.getContent().stream()
                        .map(
                                post -> {
                                    boolean isBookmarked = false;
                                    boolean isLiked = false;
                                    long likeCount =
                                            postLikeRepository.countByPostIdAndIsActiveTrue(
                                                    post.getId());

                                    if (currentUserId != null) {
                                        isBookmarked =
                                                bookMarkRepository
                                                        .existsByPostIdAndUserIdAndIsActiveTrue(
                                                                post.getId(), currentUserId);
                                        isLiked =
                                                postLikeRepository
                                                        .existsByPostIdAndUserIdAndIsActiveTrue(
                                                                post.getId(), currentUserId);
                                    }

                                    String profilePath = post.getUser().getProfile();
                                    String fullProfileUrl =
                                            fileStorageService.getProfileImageUrl(profilePath);
                                    Long totalCommentCount =
                                            postCommentRepository.countByPostId(post.getId());

                                    return PostSummaryResponse.builder()
                                            .id(post.getId())
                                            .userId(post.getUser().getId())
                                            .author(post.getUser().getNickname())
                                            .authorProfile(fullProfileUrl)
                                            .createdAt(post.getCreatedAt())
                                            .content(post.getContent())
                                            .rating(post.getRating())
                                            .friendsId(post.getFriendsId())
                                            .routeId(post.getRouteId())
                                            .mateId(post.getMateId())
                                            .isShared(post.isShared())
                                            .category(post.getCategory())
                                            .categoryName(
                                                    post.getCategory() != null
                                                            ? post.getCategory().getName()
                                                            : "일반")
                                            .recentComments(
                                                    postCommentService.getTop3PostComment(
                                                            post.getId()))
                                            .imageUrls(
                                                    fileStorageService.getImageUrls(
                                                            post.getImagePaths()))
                                            .videoUrls(
                                                    fileStorageService.getVideoUrls(
                                                            post.getVideoPaths()))
                                            .isBookmarked(isBookmarked)
                                            .isLiked(isLiked)
                                            .viewCount(post.getViewCount())
                                            .likeCount(likeCount)
                                            .tags(
                                                    post.getTags() != null
                                                                    && !post.getTags().isEmpty()
                                                            ? Arrays.asList(
                                                                    post.getTags().split(","))
                                                            : new ArrayList<>())
                                            .referenceImageUrl(resolveReferenceImageUrl(post))
                                            .referenceImageUrls(resolveReferenceImageUrls(post))
                                            .totalCommentCount(totalCommentCount)
                                            .build();
                                })
                        .toList();

        PostPageResponse response =
                PostPageResponse.builder()
                        .posts(postList)
                        .currentPage(postPage.getNumber() + 1)
                        .totalPages(postPage.getTotalPages())
                        .totalElements(postPage.getTotalElements())
                        .isFirst(postPage.isFirst())
                        .isLast(postPage.isLast())
                        .build();

        return new RsData<>("200", "게시글 목록을 조회했습니다.", response);
    }

    /** 특정 게시글의 상세 내용을 조회합니다. */
    @Transactional
    public RsData<PostSummaryResponse> getPostById(Long postId, Long currentUserId) {
        Post post = findById(postId);

        if (currentUserId != null) {
            LocalDate today = LocalDate.now();
            Optional<PostViewHistory> historyOpt =
                    postViewHistoryRepository.findByPostIdAndUserId(postId, currentUserId);

            if (historyOpt.isEmpty()) {
                post.incrementViewCount();
                postViewHistoryRepository.save(
                        PostViewHistory.builder()
                                .postId(postId)
                                .userId(currentUserId)
                                .lastViewDate(today)
                                .build());
            } else {
                PostViewHistory history = historyOpt.get();
                if (!history.getLastViewDate().isEqual(today)) {
                    post.incrementViewCount();
                    history.updateDate(today);
                }
            }
        } else {
            post.incrementViewCount();
        }

        boolean isBookmarked = false;
        boolean isLiked = false;
        long likeCount = postLikeRepository.countByPostIdAndIsActiveTrue(postId);

        if (currentUserId != null) {
            isBookmarked =
                    bookMarkRepository.existsByPostIdAndUserIdAndIsActiveTrue(
                            postId, currentUserId);
            isLiked =
                    postLikeRepository.existsByPostIdAndUserIdAndIsActiveTrue(
                            postId, currentUserId);
        }

        String fullProfileUrl = fileStorageService.getProfileImageUrl(post.getUser().getProfile());

        PostSummaryResponse response =
                PostSummaryResponse.builder()
                        .author(post.getUser().getNickname())
                        .authorProfile(fullProfileUrl)
                        .userId(post.getUser().getId())
                        .createdAt(post.getCreatedAt())
                        .id(postId)
                        .friendsId(post.getFriendsId())
                        .routeId(post.getRouteId())
                        .mateId(post.getMateId())
                        .content(post.getContent())
                        .rating(post.getRating())
                        .category(post.getCategory())
                        .categoryName(
                                post.getCategory() != null ? post.getCategory().getName() : "일반")
                        .imageUrls(fileStorageService.getImageUrls(post.getImagePaths()))
                        .videoUrls(fileStorageService.getVideoUrls(post.getVideoPaths()))
                        .isBookmarked(isBookmarked)
                        .isLiked(isLiked)
                        .likeCount(likeCount)
                        .viewCount(post.getViewCount())
                        .tags(
                                post.getTags() != null && !post.getTags().isEmpty()
                                        ? Arrays.asList(post.getTags().split(","))
                                        : new ArrayList<>())
                        .referenceImageUrl(resolveReferenceImageUrl(post))
                        .referenceImageUrls(resolveReferenceImageUrls(post))
                        .build();

        return new RsData<>("200", "게시글을 조회했습니다.", response);
    }

    /** 인기글 조회 로직 */
    @Transactional
    public RsData<List<PostSummaryResponse>> getPopularPosts(Long currentUserId) {
        List<Post> popularPosts = postRepository.findRealTimePopularPosts(currentUserId);

        return new RsData<>(
                "200",
                "인기글 조회 성공",
                popularPosts.stream()
                        .limit(5)
                        .map(
                                post ->
                                        PostSummaryResponse.builder()
                                                .id(post.getId())
                                                .content(post.getContent())
                                                .likeCount(
                                                        postLikeRepository
                                                                .countByPostIdAndIsActiveTrue(
                                                                        post.getId()))
                                                .viewCount(post.getViewCount())
                                                .author(
                                                        post.getUser() != null
                                                                ? post.getUser().getNickname()
                                                                : "알 수 없음")
                                                .createdAt(post.getCreatedAt())
                                                .category(post.getCategory())
                                                .categoryName(
                                                        post.getCategory() != null
                                                                ? post.getCategory().getName()
                                                                : "일반")
                                                .build())
                        .toList());
    }

    /** 특정 게시글을 수정합니다. (카테고리 수정 로직 추가) */
    @Transactional
    public RsData<?> modPost(Long postId, Long userId, CreatePostRequest request) {
        Post post = findById(postId);

        if (!isOwner(post, userId)) {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }

        PostCategory category =
                (request.getCategory() != null) ? request.getCategory() : PostCategory.UNDEFINED;

        List<String> newImagePaths = fileStorageService.saveImages(request.getImages());
        List<String> newVideoPaths = fileStorageService.saveVideos(request.getVideos());

        try {
            List<String> currentPaths = new ArrayList<>(post.getImagePaths());
            List<String> keptImagePaths = new ArrayList<>();

            if (request.getKeepImageUrls() != null) {
                for (String url : request.getKeepImageUrls()) {
                    String path = url.substring(url.indexOf("/images/") + 8);
                    if (currentPaths.contains(path)) {
                        keptImagePaths.add(path);
                    }
                }
            }

            List<String> pathsToDelete =
                    currentPaths.stream().filter(path -> !keptImagePaths.contains(path)).toList();
            if (!pathsToDelete.isEmpty()) {
                fileStorageService.deleteImages(pathsToDelete);
            }

            List<String> currentVideoPaths = new ArrayList<>(post.getVideoPaths());
            List<String> keptVideoPaths = new ArrayList<>();
            if (request.getKeepVideoUrls() != null) {
                for (String url : request.getKeepVideoUrls()) {
                    String path = url.substring(url.indexOf("/videos/") + 8);
                    if (currentVideoPaths.contains(path)) keptVideoPaths.add(path);
                }
            }
            List<String> videosToDelete =
                    currentVideoPaths.stream().filter(p -> !keptVideoPaths.contains(p)).toList();
            if (!videosToDelete.isEmpty()) fileStorageService.deleteVideos(videosToDelete);

            List<String> finalImagePaths = new ArrayList<>(keptImagePaths);
            if (newImagePaths != null) {
                finalImagePaths.addAll(newImagePaths);
            }

            List<String> finalVideoPaths = new ArrayList<>(keptVideoPaths);
            if (newVideoPaths != null) finalVideoPaths.addAll(newVideoPaths);

            post.setContent(request.getContent());
            post.setCategory(category);
            post.setShared(request.getShared() != null ? request.getShared() : false);
            post.setImagePaths(finalImagePaths);
            post.setVideoPaths(finalVideoPaths);
            post.setTags(request.getTags());

            if (request.getSelectedKeywords() != null) {
                post.setSelectedKeywords(new ArrayList<>(request.getSelectedKeywords()));
            }

            if (request.getFriendsId() != null) {
                post.setFriendsId(request.getFriendsId());
            }
            if (request.getRouteId() != null) {
                post.setRouteId(request.getRouteId());
            }
            if (request.getMateId() != null) {
                post.setMateId(request.getMateId());
            }
            if (request.getRating() != null) {
                post.setRating(request.getRating());
            }

            integratedSearchRepository
                    .findByDomainTypeAndDomainId("POST", postId)
                    .ifPresentOrElse(
                            existingSearch -> {
                                existingSearch.updateFrom(post);
                                integratedSearchRepository.save(existingSearch);
                            },
                            () -> {
                                integratedSearchRepository.save(IntegratedSearch.from(post));
                            });

            CreatePostResponse response =
                    CreatePostResponse.builder()
                            .id(postId)
                            .createdAt(post.getCreatedAt())
                            .content(post.getContent())
                            .rating(post.getRating())
                            .friendsId(post.getFriendsId())
                            .routeId(post.getRouteId())
                            .mateId(post.getMateId())
                            .imageUrls(fileStorageService.getImageUrls(post.getImagePaths()))
                            .videoUrls(fileStorageService.getVideoUrls(post.getVideoPaths()))
                            .selectedKeywords(post.getSelectedKeywords())
                            .tags(post.getTags())
                            .build();

            return new RsData<>("200", "게시글이 수정되었습니다.", response);

        } catch (Exception e) {
            fileStorageService.deleteImages(newImagePaths);
            fileStorageService.deleteVideos(newVideoPaths);
            throw e;
        }
    }

    /** 특정 게시글을 삭제합니다. */
    @Transactional
    public ResponseEntity<Void> deletePost(Long postId, Long userId, String role) {
        Post post = findById(postId);
        boolean isAdmin = role.equals("ROLE_ADMIN") || role.equals("ADMIN");

        if (isOwner(post, userId) || isAdmin) {
            fileStorageService.deleteImages(post.getImagePaths());
            fileStorageService.deleteVideos(post.getVideoPaths());

            postRepository.delete(post);
            integratedSearchRepository.deleteByDomainTypeAndDomainId("POST", postId);
            return ResponseEntity.noContent().build();
        } else {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    public Post findById(Long postId) {
        return postRepository
                .findById(postId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }

    private boolean isOwner(Post post, Long userId) {
        return post.getUser().getId().equals(userId);
    }

    private void validateProfanity(String text, String fieldName) {
        if (text == null || text.isEmpty()) return;

        String lowerText = text.toLowerCase();
        for (String profanity : PROFANITY_WORDS) {
            String p = profanity.toLowerCase();
            if (p.matches("^[a-z]+$")) {
                if (java.util.regex.Pattern.compile("\\b" + p + "\\b").matcher(lowerText).find()) {
                    throw new BusinessLogicException(ExceptionCode.PROFANITY_DETECTED);
                }
            } else {
                if (lowerText.contains(p)) {
                    throw new BusinessLogicException(ExceptionCode.PROFANITY_DETECTED);
                }
            }
        }
    }

    private String resolveReferenceImageUrl(Post post) {
        if (post.getFriendsId() != null) {
            return benefitPartnerRepository
                    .findById(post.getFriendsId())
                    .map(
                            bp -> {
                                if (bp.getPhoto() != null && !bp.getPhoto().isEmpty()) {
                                    return fileStorageService.getFriendsImageUrl(bp.getPhoto());
                                } else if (bp.getImages() != null && !bp.getImages().isEmpty()) {
                                    return fileStorageService.getFriendsImageUrl(
                                            bp.getImages().get(0).getImagePath());
                                }
                                return null;
                            })
                    .orElse(null);
        } else if (post.getRouteId() != null) {
            return routeRepository
                    .findById(post.getRouteId())
                    .map(
                            r -> {
                                if (r.getCoverImagePath() != null
                                        && !r.getCoverImagePath().isEmpty()) {
                                    return fileStorageService.getFriendsImageUrl(
                                            r.getCoverImagePath());
                                }
                                return null;
                            })
                    .orElse(null);
        } else if (post.getMateId() != null) {
            return supporterRepository
                    .findById(post.getMateId())
                    .map(
                            s -> {
                                if (s.getUser() != null) {
                                    List<Route> myRoutes =
                                            routeRepository
                                                    .findByUserIdAndIsDraftFalseOrderByIdDesc(
                                                            s.getUser().getId());
                                    if (myRoutes != null && !myRoutes.isEmpty()) {
                                        for (Route r : myRoutes) {
                                            if (r.getCoverImagePath() != null
                                                    && !r.getCoverImagePath().isEmpty()) {
                                                return fileStorageService.getRouteImageUrl(
                                                        r.getCoverImagePath());
                                            }
                                        }
                                    }
                                }

                                if (s.getProfileImageUrl() != null
                                        && !s.getProfileImageUrl().isEmpty()) {
                                    String url = s.getProfileImageUrl();
                                    if (url.startsWith("http://") || url.startsWith("https://")) {
                                        return url;
                                    }
                                    return fileStorageService.getProfileImageUrl(url);
                                }
                                return null;
                            })
                    .orElse(null);
        }
        return null;
    }

    private List<String> resolveReferenceImageUrls(Post post) {
        if (post.getRouteId() != null) {
            return routeRepository
                    .findById(post.getRouteId())
                    .map(
                            r -> {
                                List<String> hoverPaths = r.getHoverImagePaths();
                                if (hoverPaths != null && !hoverPaths.isEmpty()) {
                                    return hoverPaths.stream()
                                            .map(fileStorageService::getFriendsImageUrl)
                                            .toList();
                                }
                                return new ArrayList<String>();
                            })
                    .orElse(new ArrayList<>());
        } else if (post.getMateId() != null) {
            return supporterRepository
                    .findById(post.getMateId())
                    .map(
                            s -> {
                                if (s.getUser() != null) {
                                    List<Route> myRoutes =
                                            routeRepository
                                                    .findByUserIdAndIsDraftFalseOrderByIdDesc(
                                                            s.getUser().getId());
                                    if (myRoutes != null && !myRoutes.isEmpty()) {
                                        return myRoutes.stream()
                                                .map(Route::getCoverImagePath)
                                                .filter(path -> path != null && !path.isBlank())
                                                .map(fileStorageService::getRouteImageUrl)
                                                .limit(4)
                                                .toList();
                                    }
                                }
                                return new ArrayList<String>();
                            })
                    .orElse(new ArrayList<>());
        }
        return new ArrayList<>();
    }

    /** 내가 쓴 게시글 목록 조회 */
    @Transactional(readOnly = true)
    public RsData<PostPageResponse> getMyPosts(int page, int size, Long userId) {

        Pageable pageable =
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Post> postPage = postRepository.findAllByUserId(userId, pageable);

        List<PostSummaryResponse> postList =
                postPage.getContent().stream()
                        .map(
                                post -> {
                                    boolean isBookmarked =
                                            bookMarkRepository
                                                    .existsByPostIdAndUserIdAndIsActiveTrue(
                                                            post.getId(), userId);
                                    boolean isLiked =
                                            postLikeRepository
                                                    .existsByPostIdAndUserIdAndIsActiveTrue(
                                                            post.getId(), userId);
                                    long likeCount =
                                            postLikeRepository.countByPostIdAndIsActiveTrue(
                                                    post.getId());

                                    String fullProfileUrl =
                                            fileStorageService.getProfileImageUrl(
                                                    post.getUser().getProfile());

                                    return PostSummaryResponse.builder()
                                            .id(post.getId())
                                            .author(post.getUser().getNickname())
                                            .authorProfile(fullProfileUrl)
                                            .createdAt(post.getCreatedAt())
                                            .content(post.getContent())
                                            .category(post.getCategory())
                                            .categoryName(
                                                    post.getCategory() != null
                                                            ? post.getCategory().getName()
                                                            : "일반")
                                            .recentComments(
                                                    postCommentService.getTop3PostComment(
                                                            post.getId()))
                                            .imageUrls(
                                                    fileStorageService.getImageUrls(
                                                            post.getImagePaths()))
                                            .videoUrls(
                                                    fileStorageService.getVideoUrls(
                                                            post.getVideoPaths()))
                                            .isBookmarked(isBookmarked)
                                            .isLiked(isLiked)
                                            .viewCount(post.getViewCount())
                                            .likeCount(likeCount)
                                            .build();
                                })
                        .toList();

        PostPageResponse response =
                PostPageResponse.builder()
                        .posts(postList)
                        .currentPage(postPage.getNumber() + 1)
                        .totalPages(postPage.getTotalPages())
                        .totalElements(postPage.getTotalElements())
                        .isFirst(postPage.isFirst())
                        .isLast(postPage.isLast())
                        .build();

        return new RsData<>("200", "내가 쓴 글 목록을 조회했습니다.", response);
    }

    @Transactional(readOnly = true)
    public RsData<PostPageResponse> getLikedPosts(int page, int size, Long userId) {
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<Post> postPage = postLikeRepository.findAllPostByUserId(userId, pageable);

        List<PostSummaryResponse> postDtos =
                postPage.getContent().stream()
                        .map(
                                post ->
                                        PostSummaryResponse.builder()
                                                .id(post.getId())
                                                .content(post.getContent())
                                                .author(post.getUser().getNickname())
                                                .createdAt(post.getCreatedAt())
                                                .categoryName(
                                                        post.getCategory() != null
                                                                ? post.getCategory().name()
                                                                : "일반")
                                                .likeCount(post.getLikeCount())
                                                .viewCount(post.getViewCount())
                                                .imageUrls(
                                                        fileStorageService.getImageUrls(
                                                                post.getImagePaths()))
                                                .isLiked(true)
                                                .build())
                        .toList();

        PostPageResponse response =
                PostPageResponse.builder()
                        .posts(postDtos)
                        .currentPage(page)
                        .totalPages(postPage.getTotalPages())
                        .totalElements(postPage.getTotalElements())
                        .isFirst(postPage.isFirst())
                        .isLast(postPage.isLast())
                        .build();

        return new RsData<>("200", "좋아요 한 글 조회 성공", response);
    }

    /** 특정 매장(BenefitPartner)에 작성된 리뷰 목록을 조회합니다. */
    @Transactional(readOnly = true)
    public RsData<List<PostSummaryResponse>> getReviewsByPartner(Long partnerId) {
        List<Post> reviews =
                postRepository.findAllByFriendsIdAndCategoryOrderByCreatedAtDesc(
                        partnerId, PostCategory.REVIEW);

        List<PostSummaryResponse> response =
                reviews.stream()
                        .map(
                                post -> {
                                    String profilePath = post.getUser().getProfile();
                                    String fullProfileUrl =
                                            fileStorageService.getProfileImageUrl(profilePath);

                                    return PostSummaryResponse.builder()
                                            .id(post.getId())
                                            .userId(post.getUser().getId())
                                            .author(post.getUser().getNickname())
                                            .authorProfile(fullProfileUrl)
                                            .content(post.getContent())
                                            .rating(post.getRating())
                                            .isShared(post.isShared())
                                            .createdAt(post.getCreatedAt())
                                            .imageUrls(
                                                    fileStorageService.getImageUrls(
                                                            post.getImagePaths()))
                                            .videoUrls(
                                                    fileStorageService.getVideoUrls(
                                                            post.getVideoPaths()))
                                            .selectedKeywords(post.getSelectedKeywords())
                                            .build();
                                })
                        .toList();

        return new RsData<>("200", "매장 리뷰 목록을 조회했습니다.", response);
    }

    /** 특정 매장의 평균 별점을 계산합니다. */
    public double getAverageRating(Long friendsId) {
        List<Post> reviews =
                postRepository.findAllByFriendsIdAndCategoryOrderByCreatedAtDesc(
                        friendsId, PostCategory.REVIEW);
        if (reviews.isEmpty()) return 0.0;

        double sum =
                reviews.stream()
                        .mapToInt(post -> post.getRating() != null ? post.getRating() : 0)
                        .sum();

        return Math.round((sum / reviews.size()) * 10) / 10.0;
    }

    public long getReviewCount(Long friendsId) {
        return postRepository.countByFriendsIdAndCategory(friendsId, PostCategory.REVIEW);
    }

    /** 특정 루트(Route)에 작성된 리뷰 목록을 조회합니다. */
    @Transactional(readOnly = true)
    public RsData<List<PostSummaryResponse>> getReviewsByRoute(Long routeId) {
        List<Post> reviews =
                postRepository.findAllByRouteIdAndCategoryOrderByCreatedAtDesc(
                        routeId, PostCategory.REVIEW);

        List<PostSummaryResponse> response =
                reviews.stream()
                        .map(
                                post -> {
                                    String fullProfileUrl =
                                            fileStorageService.getProfileImageUrl(
                                                    post.getUser().getProfile());

                                    return PostSummaryResponse.builder()
                                            .id(post.getId())
                                            .userId(post.getUser().getId())
                                            .author(post.getUser().getNickname())
                                            .authorProfile(fullProfileUrl)
                                            .content(post.getContent())
                                            .rating(post.getRating())
                                            .isShared(post.isShared())
                                            .createdAt(post.getCreatedAt())
                                            .imageUrls(
                                                    fileStorageService.getImageUrls(
                                                            post.getImagePaths()))
                                            .videoUrls(
                                                    fileStorageService.getVideoUrls(
                                                            post.getVideoPaths()))
                                            .build();
                                })
                        .toList();

        return new RsData<>("200", "코스 리뷰 목록을 조회했습니다.", response);
    }

    public double getRouteAverageRating(Long routeId) {
        List<Post> reviews =
                postRepository.findAllByRouteIdAndCategoryOrderByCreatedAtDesc(
                        routeId, PostCategory.REVIEW);

        if (reviews.isEmpty()) return 0.0;
        double sum =
                reviews.stream()
                        .mapToInt(post -> post.getRating() != null ? post.getRating() : 0)
                        .sum();

        return Math.round((sum / reviews.size()) * 10) / 10.0;
    }

    public long getRouteReviewCount(Long routeId) {
        return postRepository.countByRouteIdAndCategory(routeId, PostCategory.REVIEW);
    }

    @Transactional(readOnly = true)
    public RsData<List<PostSummaryResponse>> getReviewsByMate(Long mateId) {
        List<Post> reviews =
                postRepository.findAllByMateIdAndCategoryOrderByCreatedAtDesc(
                        mateId, PostCategory.REVIEW);

        List<PostSummaryResponse> response =
                reviews.stream()
                        .map(
                                post -> {
                                    String fullProfileUrl =
                                            fileStorageService.getProfileImageUrl(
                                                    post.getUser().getProfile());

                                    return PostSummaryResponse.builder()
                                            .id(post.getId())
                                            .userId(post.getUser().getId())
                                            .author(post.getUser().getNickname())
                                            .authorProfile(fullProfileUrl)
                                            .content(post.getContent())
                                            .rating(post.getRating())
                                            .isShared(post.isShared())
                                            .createdAt(post.getCreatedAt())
                                            .imageUrls(
                                                    fileStorageService.getImageUrls(
                                                            post.getImagePaths()))
                                            .videoUrls(
                                                    fileStorageService.getVideoUrls(
                                                            post.getVideoPaths()))
                                            .build();
                                })
                        .toList();

        return new RsData<>("200", "메이트 리뷰 목록을 조회했습니다.", response);
    }

    public double getMateAverageRating(Long mateId) {
        List<Post> reviews =
                postRepository.findAllByMateIdAndCategoryOrderByCreatedAtDesc(
                        mateId, PostCategory.REVIEW);

        if (reviews.isEmpty()) return 0.0;
        double sum =
                reviews.stream()
                        .mapToInt(post -> post.getRating() != null ? post.getRating() : 0)
                        .sum();

        return Math.round((sum / reviews.size()) * 10) / 10.0;
    }

    public long getMateReviewCount(Long mateId) {
        return postRepository.countByMateIdAndCategory(mateId, PostCategory.REVIEW);
    }

    /** 이달의 베스트 조회 (매장/루트/메이트 통합 로직) */
    @Transactional(readOnly = true)
    public RsData<List<BestItemResponse>> getMonthlyBest(String type) {
        Instant startOfMonth =
                LocalDate.now(ZoneOffset.UTC)
                        .withDayOfMonth(1)
                        .atStartOfDay()
                        .toInstant(ZoneOffset.UTC);

        List<Post> monthlyReviews =
                postRepository.findAllByCategoryAndCreatedAtAfter(
                        PostCategory.REVIEW, startOfMonth);

        Map<Long, List<Post>> grouped =
                switch (type.toUpperCase()) {
                    case "PARTNER" ->
                            monthlyReviews.stream()
                                    .filter(p -> p.getFriendsId() != null)
                                    .collect(Collectors.groupingBy(Post::getFriendsId));
                    case "ROUTE" ->
                            monthlyReviews.stream()
                                    .filter(p -> p.getRouteId() != null)
                                    .collect(Collectors.groupingBy(Post::getRouteId));
                    case "MATE" ->
                            monthlyReviews.stream()
                                    .filter(p -> p.getMateId() != null)
                                    .collect(Collectors.groupingBy(Post::getMateId));
                    default -> Map.of();
                };

        List<BestItemResponse> bestItems =
                grouped.entrySet().stream()
                        .map(
                                entry -> {
                                    Long id = entry.getKey();
                                    List<Post> reviews = entry.getValue();
                                    double avg =
                                            reviews.stream()
                                                    .mapToInt(
                                                            p ->
                                                                    p.getRating() != null
                                                                            ? p.getRating()
                                                                            : 0)
                                                    .average()
                                                    .orElse(0.0);

                                    String finalName;

                                    if ("PARTNER".equalsIgnoreCase(type)) {
                                        finalName =
                                                benefitPartnerRepository
                                                        .findById(id)
                                                        .map(BenefitPartner::getBusinessName)
                                                        .orElse("알 수 없음");

                                    } else if ("ROUTE".equalsIgnoreCase(type)) {
                                        finalName =
                                                routeRepository
                                                        .findById(id)
                                                        .map(Route::getTitle)
                                                        .orElse("알 수 없음");

                                    } else if ("MATE".equalsIgnoreCase(type)) {
                                        finalName =
                                                supporterRepository
                                                        .findById(id)
                                                        .map(Supporter::getName)
                                                        .orElse("알 수 없음");

                                    } else {
                                        finalName = "알 수 없음";
                                    }

                                    return BestItemResponse.builder()
                                            .id(id)
                                            .name(finalName)
                                            .averageRating(Math.round(avg * 10) / 10.0)
                                            .reviewCount((long) reviews.size())
                                            .type(type.toUpperCase())
                                            .build();
                                })
                        .sorted(
                                Comparator.comparing(BestItemResponse::getAverageRating)
                                        .reversed()
                                        .thenComparing(BestItemResponse::getReviewCount)
                                        .reversed())
                        .limit(3)
                        .toList();

        return new RsData<>("200", "이달의 베스트 " + type + " 조회 성공", bestItems);
    }

    @Transactional(readOnly = true)
    public RsData<PostSummaryResponse> getLatestNotice() {
        return postRepository
                .findFirstByCategoryOrderByCreatedAtDesc(PostCategory.NOTICE)
                .map(
                        post -> {
                            String fullProfileUrl =
                                    fileStorageService.getProfileImageUrl(
                                            post.getUser().getProfile());
                            return new RsData<>(
                                    "200",
                                    "최신 공지 조회 성공",
                                    PostSummaryResponse.builder()
                                            .id(post.getId())
                                            .content(post.getContent())
                                            .author(post.getUser().getNickname())
                                            .authorProfile(fullProfileUrl)
                                            .createdAt(post.getCreatedAt())
                                            .category(post.getCategory())
                                            .build());
                        })
                .orElse(new RsData<>("404", "공지사항이 없습니다.", null));
    }

    @Transactional(readOnly = true)
    public List<CreatePostResponse.SitemapDto> getSitemapPostList() {
        return postRepository.findSitemapData();
    }

    @Transactional
    public void deletePostByAdmin(Long postId, String reason) {
        Post post =
                postRepository
                        .findById(postId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));

        User author = post.getUser();

        notificationService.sendNotification(author, DomainType.COMMUNITY, "게시글 삭제 알림", reason);

        postRepository.delete(post);
        postRepository.flush();
    }
}
