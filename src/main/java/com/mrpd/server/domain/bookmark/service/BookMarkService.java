package com.mrpd.server.domain.bookmark.service;

import com.mrpd.server.domain.bookmark.dto.response.CombinedBookMarkDto;
import com.mrpd.server.domain.bookmark.dto.response.CombinedBookmarkItemResponse;
import com.mrpd.server.domain.bookmark.dto.response.MyBookmarkResponse;
import com.mrpd.server.domain.bookmark.entity.BookMark;
import com.mrpd.server.domain.bookmark.repository.BookMarkRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.dto.response.RouteDetailResponse;
import com.mrpd.server.domain.localroute.dto.response.RouteListResponse;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.repository.RouteItemLikeRepository;
import com.mrpd.server.domain.localroute.repository.RouteLikeRepository;
import com.mrpd.server.domain.localroute.service.RouteService;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.postcomment.repository.PostCommentRepository;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.PartnerType;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.supporter.service.SupporterService;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * 북마크(BookMark) 관련 비즈니스 로직을 처리하는 서비스 클래스 게시글에 대한 북마크 추가/취소 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookMarkService {

    private final BookMarkRepository bookMarkRepository;
    private final PostService postService;
    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final RouteService routeService;
    private final RouteLikeRepository routeLikeRepository;
    private final SupporterRepository supporterRepository;
    private final SupporterService supporterService;
    private final PostCommentRepository postCommentRepository;
    private final RouteItemLikeRepository routeItemLikeRepository;

    /**
     * 게시글 북마크 토글 메서드
     *
     * <p>특정 게시글에 대한 사용자의 북마크 상태를 토글합니다. - 기존 북마크가 없으면 새로 생성합니다. - 기존 북마크가 활성화되어 있으면 비활성화합니다 (취소). -
     * 기존 북마크가 비활성화되어 있으면 다시 활성화합니다.
     *
     * @param postId 북마크할 게시글의 ID
     * @param userId 북마크를 수행할 사용자의 ID
     * @return 북마크 토글 결과 응답 (RsData) - "북마크를 추가했습니다." (새로 생성) - "북마크를 취소했습니다." (활성 → 비활성) - "북마크를 다시
     *     추가했습니다." (비활성 → 활성)
     */
    @Transactional
    public RsData<?> toggleBookMark(Long postId, Long userId) {

        Post post = postService.findById(postId);

        User user = userService.findById(userId);

        Optional<BookMark> existingBookMark = bookMarkRepository.findByPostAndUser(post, user);

        if (existingBookMark.isPresent()) {
            BookMark bookMark = existingBookMark.get();
            if (bookMark.getIsActive()) {
                bookMark.cancelBookMark(); // 북마크 취소
                return new RsData<>("200", "북마크를 취소했습니다.");
            } else {
                bookMark.reactivateBookMark(); // 다시 활성화
                return new RsData<>("200", "북마크를 다시 추가했습니다.");
            }
        } else {
            BookMark newBookMark = BookMark.builder().post(post).user(user).isActive(true).build();
            bookMarkRepository.save(newBookMark);
            return new RsData<>("200", "북마크를 추가했습니다.");
        }
    }

    @Transactional
    public RsData<MyBookmarkResponse> getMyBookmarks(Long userId, Pageable pageable) {
        Page<BookMark> bookmarkPage = bookMarkRepository.findActiveByUserId(userId, pageable);

        List<PostSummaryResponse> postDtos =
                bookmarkPage.getContent().stream()
                        .map(
                                bookmark -> {
                                    Post post = bookmark.getPost();
                                    return PostSummaryResponse.builder()
                                            .id(post.getId())
                                            .content(post.getContent())
                                            .category(post.getCategory())
                                            .categoryName(
                                                    post.getCategory() != null
                                                            ? post.getCategory().getName()
                                                            : "일반")
                                            .createdAt(post.getCreatedAt())
                                            .viewCount(post.getViewCount())
                                            .author(post.getUser().getNickname())
                                            .imageUrls(
                                                    fileStorageService.getImageUrls(
                                                            post.getImagePaths()))
                                            .isBookmarked(true)
                                            .likeCount((long) post.getPostLikes().size())
                                            .build();
                                })
                        .collect(Collectors.toList());

        MyBookmarkResponse response =
                MyBookmarkResponse.builder()
                        .posts(postDtos)
                        .totalPages(bookmarkPage.getTotalPages())
                        .totalElements(bookmarkPage.getTotalElements())
                        .build();

        return new RsData<>("200", "북마크 목록 조회 성공", response);
    }

    /**
     * 여행 경로(Route) 북마크 토글 메서드
     *
     * @param routeId 북마크할 여행 경로의 ID
     * @param userId 북마크를 수행할 사용자의 ID
     * @return 북마크 토글 결과 응답 (RsData)
     */
    @Transactional
    public RsData<?> toggleRouteBookMark(Long routeId, Long userId) {

        User user = userService.findById(userId);

        Route route = routeService.findById(routeId);

        Optional<BookMark> existingBookMark = bookMarkRepository.findByRouteAndUser(route, user);

        if (existingBookMark.isPresent()) {
            BookMark bookMark = existingBookMark.get();
            if (bookMark.getIsActive()) {
                bookMark.cancelBookMark();
                return new RsData<>("200", "북마크를 취소했습니다.");
            } else {
                bookMark.reactivateBookMark();
                return new RsData<>("200", "북마크를 다시 추가했습니다.");
            }
        } else {
            BookMark newBookMark =
                    BookMark.builder().user(user).route(route).isActive(true).build();
            bookMarkRepository.save(newBookMark);
            return new RsData<>("200", "북마크를 추가했습니다.");
        }
    }

    @Transactional
    public RsData<?> getMyRouteBookmarks(Long userId, Pageable pageable) {
        Page<BookMark> bookmarkPage = bookMarkRepository.findActiveRoutesByUserId(userId, pageable);

        List<RouteListResponse> routeListResponses =
                bookmarkPage.getContent().stream()
                        .map(
                                bookmark -> {
                                    Route route = bookmark.getRoute();

                                    Double avg = postService.getRouteAverageRating(route.getId());
                                    Long count = postService.getRouteReviewCount(route.getId());

                                    long likeCount =
                                            routeLikeRepository.countByRouteIdAndIsActiveTrue(
                                                    route.getId());
                                    boolean isLiked =
                                            routeLikeRepository
                                                    .existsByRouteIdAndUserIdAndIsActiveTrue(
                                                            route.getId(), userId);

                                    boolean isBookmarked =
                                            bookMarkRepository
                                                    .existsByRouteIdAndUserIdAndIsActiveTrue(
                                                            route.getId(), userId);

                                    String userProfileUrl =
                                            supporterRepository
                                                    .findByUserId(route.getUser().getId())
                                                    .map(
                                                            supporter ->
                                                                    fileStorageService
                                                                            .getProfileImageUrl(
                                                                                    supporter
                                                                                            .getProfileImageUrl()))
                                                    .orElse(null);

                                    return RouteListResponse.from(
                                            route,
                                            fileStorageService,
                                            avg,
                                            count,
                                            likeCount,
                                            isLiked,
                                            isBookmarked,
                                            userProfileUrl);
                                })
                        .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("routes", routeListResponses);
        response.put("totalPages", bookmarkPage.getTotalPages());
        response.put("totalElements", bookmarkPage.getTotalElements());

        return new RsData<>("200", "여행 경로 북마크 목록 조회 성공", response);
    }

    @Transactional
    public RsData<?> toggleMateBookMark(Long mateId, Long userId) {
        User user = userService.findById(userId);
        Supporter mate =
                supporterRepository
                        .findById(mateId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        Optional<BookMark> existingBookMark = bookMarkRepository.findBySupporterAndUser(mate, user);

        boolean isLiked;
        if (existingBookMark.isPresent()) {
            BookMark bookMark = existingBookMark.get();
            if (bookMark.getIsActive()) {
                bookMark.cancelBookMark();
                isLiked = false;
            } else {
                bookMark.reactivateBookMark();
                isLiked = true;
            }
        } else {
            BookMark newBookMark =
                    BookMark.builder().user(user).supporter(mate).isActive(true).build();
            bookMarkRepository.save(newBookMark);
            isLiked = true;
        }

        long likeCount = bookMarkRepository.countBySupporterIdAndIsActiveTrue(mateId);

        Map<String, Object> data = new HashMap<>();
        data.put("isLiked", isLiked);
        data.put("likeCount", likeCount);

        return new RsData<>("200", "좋아요 처리 성공", data);
    }

    @Transactional
    public RsData<Map<String, Object>> getMyLikedMates(Long userId, Pageable pageable) {

        Page<BookMark> bookmarkPage =
                bookMarkRepository.findActiveSupportersByUserId(userId, pageable);
        List<SupporterResponse> mateDtos = new ArrayList<>();

        for (BookMark bookmark : bookmarkPage.getContent()) {
            try {
                if (bookmark.getIsActive() == null || !bookmark.getIsActive()) {
                    continue;
                }

                Long supporterId = bookmark.getSupporter().getId();
                SupporterResponse response =
                        supporterService.getApprovedMateDetail(supporterId, userId);

                if (response != null) {
                    mateDtos.add(response);
                }
            } catch (Exception e) {
                log.error("북마크 루프 정제 중 예외 발생: {}", e.getMessage(), e);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("mates", mateDtos);
        response.put("totalPages", bookmarkPage.getTotalPages());
        response.put("totalElements", bookmarkPage.getTotalElements());

        return new RsData<>("200", "좋아요한 메이트 목록 조회 성공", response);
    }

    @Transactional
    public RsData<Map<String, Object>> getMyCombinedBookmarks(Long userId, Pageable pageable) {
        Page<CombinedBookMarkDto> bookmarkPage =
                bookMarkRepository.findCombinedBookmarks(userId, pageable);
        List<CombinedBookmarkItemResponse> combinedItems = new ArrayList<>();

        for (CombinedBookMarkDto dto : bookmarkPage.getContent()) {
            try {
                CombinedBookmarkItemResponse.CombinedBookmarkItemResponseBuilder builder =
                        CombinedBookmarkItemResponse.builder()
                                .id(dto.getId())
                                .itemType(dto.getItemType())
                                .createdAt(dto.getCreatedAt());

                if ("COMMUNITY".equals(dto.getItemType()) && dto.getPostId() != null) {
                    Post post = postService.findById(dto.getPostId());
                    Long totalCommentCount = postCommentRepository.countByPostId(post.getId());
                    builder.postDetail(
                            PostSummaryResponse.builder()
                                    .id(post.getId())
                                    .content(post.getContent())
                                    .category(post.getCategory())
                                    .categoryName(
                                            post.getCategory() != null
                                                    ? post.getCategory().getName()
                                                    : "일반")
                                    .createdAt(post.getCreatedAt())
                                    .viewCount(post.getViewCount())
                                    .author(post.getUser().getNickname())
                                    .imageUrls(
                                            fileStorageService.getImageUrls(post.getImagePaths()))
                                    .isBookmarked(true)
                                    .likeCount((long) post.getPostLikes().size())
                                    .totalCommentCount(totalCommentCount)
                                    .build());

                } else if ("ROUTE".equals(dto.getItemType()) && dto.getRouteId() != null) {
                    Route route = routeService.findById(dto.getRouteId());
                    Double avg = postService.getRouteAverageRating(route.getId());
                    Long count = postService.getRouteReviewCount(route.getId());
                    long likeCount =
                            routeLikeRepository.countByRouteIdAndIsActiveTrue(route.getId());

                    var supporterOpt = supporterRepository.findByUserId(route.getUser().getId());
                    String userProfileUrl =
                            supporterOpt
                                    .map(
                                            s ->
                                                    fileStorageService.getProfileImageUrl(
                                                            s.getProfileImageUrl()))
                                    .orElse(null);
                    Long supporterId = supporterOpt.map(BaseEntity::getId).orElse(null);
                    Status status = supporterOpt.map(Supporter::getStatus).orElse(null);
                    PartnerType partnerType =
                            supporterOpt.map(Supporter::getPartnerType).orElse(null);

                    builder.routeDetail(
                            RouteDetailResponse.from(
                                    route,
                                    fileStorageService,
                                    avg,
                                    count,
                                    likeCount,
                                    false,
                                    true,
                                    userProfileUrl,
                                    supporterId,
                                    status,
                                    partnerType,
                                    routeItemLikeRepository,
                                    userId));
                } else if ("MATE".equals(dto.getItemType())) {
                    SupporterResponse mateResponse =
                            supporterService.getApprovedMateDetail(dto.getSupporterId(), userId);
                    if (mateResponse == null) continue;
                    builder.supporterDetail(mateResponse);
                }

                combinedItems.add(builder.build());
            } catch (Exception e) {
                log.error("통합 북마크 아이템 변환 중 예외 발생: 아이템ID={}, 에러={}", dto.getId(), e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("items", combinedItems);
        result.put("totalPages", bookmarkPage.getTotalPages());
        result.put("totalElements", bookmarkPage.getTotalElements());

        return new RsData<>("200", "통합 북마크 목록 조회 성공", result);
    }
}
