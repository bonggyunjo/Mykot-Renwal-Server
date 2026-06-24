package com.mrpd.server.domain.postlike.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.dto.response.RouteDetailResponse;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.entity.RouteItem;
import com.mrpd.server.domain.localroute.repository.RouteItemLikeRepository;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.localroute.service.RouteService;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.postlike.dto.response.CombinedLikeDto;
import com.mrpd.server.domain.postlike.dto.response.CombinedLikePageResponse;
import com.mrpd.server.domain.postlike.dto.response.PostLikeResponse;
import com.mrpd.server.domain.postlike.entity.PostLike;
import com.mrpd.server.domain.postlike.repository.PostLikeRepository;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.service.SupporterService;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final PostService postService;
    private final UserService userService;
    private final SupporterService supporterService;
    private final FileStorageService fileStorageService;
    private final RouteService routeService;
    private final RouteRepository routeRepository;
    private final RouteItemLikeRepository routeItemLikeRepository;

    @Transactional
    public RsData<PostLikeResponse> toggleLike(Long postId, Long userId) {

        Post post = postService.findById(postId);
        User user = userService.findById(userId);

        Optional<PostLike> existingLike = postLikeRepository.findByPostAndUser(post, user);
        String message;
        boolean isActive;

        if (existingLike.isPresent()) {
            PostLike like = existingLike.get();
            isActive = like.getIsActive() ? like.cancelLike() : like.reactivateLike();
            message = isActive ? "좋아요를 다시 눌렀습니다." : "좋아요를 취소했습니다.";

            postLikeRepository.save(like);
        } else {
            PostLike newLike = PostLike.builder().post(post).user(user).isActive(true).build();
            postLikeRepository.save(newLike);
            message = "좋아요를 눌렀습니다.";
            isActive = true;
        }

        long activeLikeCount = postLikeRepository.countByPostIdAndIsActiveTrue(postId);
        post.setLikeCount(activeLikeCount);

        postRepository.save(post);

        PostLikeResponse response =
                PostLikeResponse.builder().isActive(isActive).likeCount(activeLikeCount).build();

        return new RsData<>("200", message, response);
    }

    @Transactional
    public RsData<CombinedLikePageResponse> getCombinedLikes(int page, int size, Long userId) {
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<CombinedLikeDto> combinedPage = postLikeRepository.findCombinedLikes(userId, pageable);

        List<CombinedLikePageResponse.CombinedItemResponse> combinedItems = new ArrayList<>();

        for (CombinedLikeDto dto : combinedPage.getContent()) {
            try {
                if ("COMMUNITY".equals(dto.getItemType())) {
                    Post post = postRepository.findById(dto.getId()).orElse(null);
                    if (post == null) continue;

                    combinedItems.add(
                            CombinedLikePageResponse.CombinedItemResponse.builder()
                                    .id(post.getId())
                                    .itemType("COMMUNITY")
                                    .createdAt(dto.getCreatedAt())
                                    .content(post.getContent())
                                    .author(post.getUser().getNickname())
                                    .categoryName(
                                            post.getCategory() != null
                                                    ? post.getCategory().name()
                                                    : "일반")
                                    .likeCount((int) post.getLikeCount())
                                    .viewCount(post.getViewCount())
                                    .imageUrls(
                                            fileStorageService.getImageUrls(post.getImagePaths()))
                                    .isLiked(true)
                                    .build());

                } else if ("MATE".equals(dto.getItemType())) {
                    SupporterResponse mateResponse =
                            supporterService.getApprovedMateDetail(dto.getId(), userId);
                    if (mateResponse == null) continue;

                    combinedItems.add(
                            CombinedLikePageResponse.CombinedItemResponse.builder()
                                    .id(dto.getId())
                                    .itemType("MATE")
                                    .createdAt(dto.getCreatedAt())
                                    .mateDetail(mateResponse)
                                    .build());
                } else if ("ROUTE".equals(dto.getItemType())) {
                    Object routeResponse = routeService.getDetail(dto.getId(), userId);
                    if (routeResponse == null) continue;

                    combinedItems.add(
                            CombinedLikePageResponse.CombinedItemResponse.builder()
                                    .id(dto.getId())
                                    .itemType("ROUTE")
                                    .createdAt(dto.getCreatedAt())
                                    .routeDetail(routeResponse)
                                    .build());
                } else if ("ROUTE_ITEM".equals(dto.getItemType())) {
                    Route route =
                            routeRepository.findByRouteItemIdWithItems(dto.getId()).orElse(null);
                    if (route == null) continue;

                    RouteItem targetItem =
                            route.getRouteItems().stream()
                                    .filter(item -> item.getId().equals(dto.getId()))
                                    .findFirst()
                                    .orElse(null);

                    if (targetItem == null) continue;

                    long itemLikeCount =
                            routeItemLikeRepository.countByRouteItemIdAndIsActiveTrue(dto.getId());
                    boolean isItemLiked =
                            userId != null
                                    && routeItemLikeRepository
                                            .existsByRouteItemIdAndUserIdAndIsActiveTrue(
                                                    dto.getId(), userId);

                    RouteDetailResponse.RouteItemResponse itemResponse =
                            RouteDetailResponse.RouteItemResponse.from(
                                    targetItem, fileStorageService, itemLikeCount, isItemLiked);

                    combinedItems.add(
                            CombinedLikePageResponse.CombinedItemResponse.builder()
                                    .id(dto.getId())
                                    .itemType("ROUTE_ITEM")
                                    .createdAt(dto.getCreatedAt())
                                    .routeId(route.getId())
                                    .routeItemDetail(itemResponse)
                                    .build());
                }
            } catch (Exception e) {
                log.error("통합 좋아요 루프 처리 중 예외 발생: {}", e.getMessage(), e);
            }
        }

        CombinedLikePageResponse response =
                CombinedLikePageResponse.builder()
                        .items(combinedItems)
                        .currentPage(page)
                        .totalPages(combinedPage.getTotalPages())
                        .totalElements(combinedPage.getTotalElements())
                        .isFirst(combinedPage.isFirst())
                        .isLast(combinedPage.isLast())
                        .build();

        return new RsData<>("200", "통합 좋아요 내역 조회 성공", response);
    }
}
