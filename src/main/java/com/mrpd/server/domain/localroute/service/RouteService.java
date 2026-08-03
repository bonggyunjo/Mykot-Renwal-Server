package com.mrpd.server.domain.localroute.service;

import com.mrpd.server.domain.bookmark.repository.BookMarkRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.dto.request.CreateRouteRequest;
import com.mrpd.server.domain.localroute.dto.response.MultiRouteRecommendationResponse;
import com.mrpd.server.domain.localroute.dto.response.RouteDetailResponse;
import com.mrpd.server.domain.localroute.dto.response.RouteListResponse;
import com.mrpd.server.domain.localroute.entity.*;
import com.mrpd.server.domain.localroute.repository.RouteItemLikeRepository;
import com.mrpd.server.domain.localroute.repository.RouteLikeRepository;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.notification.service.NotificationService;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.search.entity.IntegratedSearch;
import com.mrpd.server.domain.search.repository.IntegratedSearchRepository;
import com.mrpd.server.domain.supporter.entity.PartnerType;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.notification.DomainType;
import com.mrpd.server.global.rsdata.RsData;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RouteService {
    private final RouteRepository routeRepository;
    private final FileStorageService fileStorageService;
    private final UserService userService;
    private final PostService postService;
    private final RouteLikeRepository routeLikeRepository;
    private final SupporterRepository supporterRepository;
    private final PostRepository postRepository;
    private final IntegratedSearchRepository integratedSearchRepository;
    private final NotificationService notificationService;
    private final BookMarkRepository bookMarkRepository;
    private final RouteItemLikeRepository routeItemLikeRepository;

    @Transactional
    public RsData<?> create(
            CreateRouteRequest request,
            MultipartFile coverImage,
            List<MultipartFile> itemImages,
            Long userId) {

        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return new RsData<>("400", "코스 제목은 필수 입력 항목입니다.", null);
        }

        String coverPath =
                (coverImage != null) ? fileStorageService.saveRouteCover(coverImage) : null;

        // boolean isSupporter = supporterRepository.existsByUserId(userId);
        // Route.RegistrationType regType =
        //        isSupporter ? Route.RegistrationType.NORMAL : Route.RegistrationType.EVENT;

        Route route =
                Route.builder()
                        .title(request.getTitle())
                        .coverImagePath(coverPath)
                        .user(userService.findById(userId))
                        .duration(request.getDuration())
                        .transportation(request.getTransportation())
                        .estimatedBudget(request.getEstimatedBudget())
                        .introduction(request.getIntroduction())
                        // .registrationType(regType)
                        .isDraft(request.isDraft())
                        .build();

        Map<Integer, List<MultipartFile>> imageGroup = new HashMap<>();
        if (itemImages != null) {
            for (MultipartFile file : itemImages) {
                String name = file.getName();
                try {
                    if (name.contains("_")) {
                        int itemIdx = Integer.parseInt(name.substring(name.lastIndexOf("_") + 1));
                        imageGroup.computeIfAbsent(itemIdx, k -> new ArrayList<>()).add(file);
                    }
                } catch (Exception e) {
                    log.warn("파일 이름에서 인덱스 추출 실패: {}", name);
                }
            }
        }
        List<RouteItem> items = new ArrayList<>();
        for (int i = 0; i < request.getItems().size(); i++) {
            CreateRouteRequest.ItemRequest itemReq = request.getItems().get(i);
            String placeName = itemReq.getPlaceName();
            if (request.isDraft() && (placeName == null || placeName.trim().isEmpty())) {
                placeName = "임시 지정 장소";
            } else if (!request.isDraft() && (placeName == null || placeName.trim().isEmpty())) {
                return new RsData<>("400", (i + 1) + "번째 장소의 이름이 누락되었습니다.", null);
            }
            LocalTime parsedVisitTime = null;
            if (itemReq.getVisitTime() != null && !itemReq.getVisitTime().trim().isEmpty()) {
                try {
                    parsedVisitTime = LocalTime.parse(itemReq.getVisitTime());
                } catch (Exception e) {
                    log.warn("visitTime 파싱 실패: {}", itemReq.getVisitTime());
                }
            }
            RouteItem item =
                    RouteItem.builder()
                            .route(route)
                            .placeName(itemReq.getPlaceName())
                            .zipNo(itemReq.getZipNo())
                            .roadAddr(itemReq.getRoadAddr())
                            .detailAddr(itemReq.getDetailAddr())
                            .latitude(itemReq.getLatitude())
                            .longitude(itemReq.getLongitude())
                            .sequence(
                                    itemReq.getSequence() != null ? itemReq.getSequence() : (i + 1))
                            .visitTime(parsedVisitTime)
                            .transportMethod(
                                    itemReq.getTransportMethod() != null
                                            ? itemReq.getTransportMethod()
                                            : RouteItem.TransportMethod.WALK)
                            .transportMemo(itemReq.getTransportMemo())
                            .content(itemReq.getContent())
                            .tip(itemReq.getTip())
                            .linkUrl(itemReq.getLinkUrl())
                            .spendingTime(itemReq.getSpendingTime())
                            .expense(itemReq.getExpense() != null ? itemReq.getExpense() : 0)
                            .durationToNext(itemReq.getDurationToNext())
                            .transportExpense(
                                    itemReq.getTransportExpense() != null
                                            ? itemReq.getTransportExpense()
                                            : 0)
                            .build();
            List<RouteItemImage> routeItemImages = new ArrayList<>();
            List<MultipartFile> filesForThisItem = imageGroup.get(i);

            if (filesForThisItem != null) {
                for (MultipartFile file : filesForThisItem) {
                    String path = fileStorageService.saveRouteItemImage(file);
                    routeItemImages.add(
                            RouteItemImage.builder().imagePath(path).routeItem(item).build());
                }
            }
            item.setImages(routeItemImages);
            items.add(item);
        }
        route.setRouteItems(items);

        List<Route.RouteTag> routeTags = new ArrayList<>();

        if (request.getThemes() != null) {
            for (Route.RouteTheme theme : request.getThemes()) {
                route.addRouteTag(Route.RouteTag.builder().route(route).theme(theme).build());
            }
        }

        if (request.getTagNames() != null) {
            for (String tagName : request.getTagNames()) {
                route.addRouteTag(Route.RouteTag.builder().route(route).tagName(tagName).build());
            }
        }

        routeRepository.save(route);
        integratedSearchRepository.save(IntegratedSearch.from(route));
        return new RsData<>("201", "로컬 루트가 등록되었습니다.", route.getId());
    }

    public RsData<RouteDetailResponse> getDetail(Long id, Long currentUserId) {
        Route route = routeRepository.findById(id).orElse(null);

        if (route == null) {
            return new RsData<>("404", "로컬 루트를 찾을 수 없습니다.", null);
        }

        var supporterOpt = supporterRepository.findByUserId(route.getUser().getId());
        Long supporterId = supporterOpt.map(Supporter::getId).orElse(null);
        Status status = supporterOpt.map(Supporter::getStatus).orElse(null);
        PartnerType partnerType = supporterOpt.map(Supporter::getPartnerType).orElse(null);

        String profileUrl =
                supporterRepository
                        .findByUserId(route.getUser().getId())
                        .map(
                                supporter ->
                                        fileStorageService.getProfileImageUrl(
                                                supporter.getProfileImageUrl()))
                        .orElse(null);

        Double avgRating = postService.getRouteAverageRating(id);
        Long revCount = postService.getRouteReviewCount(id);

        long likeCount = routeLikeRepository.countByRouteIdAndIsActiveTrue(id);
        boolean isLiked =
                currentUserId != null
                        && routeLikeRepository.existsByRouteIdAndUserIdAndIsActiveTrue(
                                id, currentUserId);

        boolean isBookmarked =
                currentUserId != null
                        && bookMarkRepository.existsByRouteIdAndUserIdAndIsActiveTrue(
                                id, currentUserId);

        RouteDetailResponse response =
                RouteDetailResponse.from(
                        route,
                        fileStorageService,
                        avgRating,
                        revCount,
                        likeCount,
                        isLiked,
                        isBookmarked,
                        profileUrl,
                        supporterId,
                        status,
                        partnerType,
                        routeItemLikeRepository,
                        currentUserId);

        return new RsData<>("200", "코스 상세 정보를 조회했습니다.", response);
    }

    @Transactional(readOnly = true)
    public RsData<Page<RouteListResponse>> getList(
            Route.RouteTheme theme, Long currentUserId, Pageable pageable) {
        Page<Route> routePage =
                (theme != null)
                        ? routeRepository.findByRouteTagsThemeAndIsDraftFalseAndStatus(
                                theme, Route.RouteStatus.APPROVED, pageable)
                        : routeRepository.findByIsDraftFalseAndStatus(
                                Route.RouteStatus.APPROVED, pageable);

        List<RouteListResponse> responseContent =
                routePage.getContent().stream()
                        .map(
                                route -> {
                                    Double avg = postService.getRouteAverageRating(route.getId());
                                    Long count = postService.getRouteReviewCount(route.getId());
                                    long likeCount =
                                            routeLikeRepository.countByRouteIdAndIsActiveTrue(
                                                    route.getId());

                                    boolean isLiked =
                                            currentUserId != null
                                                    && routeLikeRepository
                                                            .existsByRouteIdAndUserIdAndIsActiveTrue(
                                                                    route.getId(), currentUserId);

                                    boolean isBookmarked =
                                            currentUserId != null
                                                    && bookMarkRepository
                                                            .existsByRouteIdAndUserIdAndIsActiveTrue(
                                                                    route.getId(), currentUserId);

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

        Page<RouteListResponse> pageResponse =
                new PageImpl<>(responseContent, pageable, routePage.getTotalElements());

        return new RsData<>("200", "코스 목록을 조회했습니다.", pageResponse);
    }

    @Transactional
    public RsData<?> update(
            Long id,
            CreateRouteRequest request,
            MultipartFile coverImage,
            List<MultipartFile> itemImages,
            Long userId) {

        Route route = routeRepository.findById(id).orElse(null);
        if (route == null) return new RsData<>("404", "로컬 루트를 찾을 수 없습니다.", null);
        boolean isAdmin = userService.findById(userId).isAdmin();
        if (!route.getUser().getId().equals(userId) && !isAdmin) {
            return new RsData<>("403", "수정 권한이 없습니다.", null);
        }

        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return new RsData<>("400", "코스 제목은 필수 입력 항목입니다.", null);
        }

        if (!request.isDraft()) {
            if (request.getIntroduction() == null || request.getIntroduction().trim().isEmpty()) {
                return new RsData<>("400", "코스 소개글을 입력해주세요.", null);
            }
            if (request.getItems() == null || request.getItems().isEmpty()) {
                return new RsData<>("400", "최소 하나 이상의 일정을 등록해야 합니다.", null);
            }
        }

        route.updateInfo(
                request.getTitle(),
                request.getDuration(),
                request.getTransportation(),
                request.getEstimatedBudget(),
                request.getIntroduction(),
                request.getRegistrationType() != null
                        ? request.getRegistrationType()
                        : route.getRegistrationType(),
                request.isDraft());

        if (coverImage != null && !coverImage.isEmpty()) {
            String newPath = fileStorageService.saveRouteCover(coverImage);
            route.setCoverImagePath(newPath);
        }

        route.getRouteTags().clear();
        if (request.getThemes() != null) {
            request.getThemes()
                    .forEach(
                            theme ->
                                    route.addRouteTag(
                                            Route.RouteTag.builder()
                                                    .route(route)
                                                    .theme(theme)
                                                    .build()));
        }
        if (request.getTagNames() != null) {
            request.getTagNames()
                    .forEach(
                            name ->
                                    route.addRouteTag(
                                            Route.RouteTag.builder()
                                                    .route(route)
                                                    .tagName(name)
                                                    .build()));
        }

        Map<Integer, List<MultipartFile>> filesByItemIdx = new HashMap<>();
        if (itemImages != null) {
            for (MultipartFile file : itemImages) {
                String name = file.getName();
                try {
                    if (name.contains("_")) {
                        int itemIdx = Integer.parseInt(name.substring(name.lastIndexOf("_") + 1));
                        filesByItemIdx.computeIfAbsent(itemIdx, k -> new ArrayList<>()).add(file);
                    }
                } catch (Exception e) {
                    log.warn("수정 중 파일 인덱스 추출 실패: {}", name);
                }
            }
        }

        Map<Long, RouteItem> existingItemMap =
                route.getRouteItems().stream()
                        .collect(Collectors.toMap(RouteItem::getId, item -> item));

        List<RouteItem> updatedItems = new ArrayList<>();

        if (request.getItems() != null) {
            for (int i = 0; i < request.getItems().size(); i++) {
                CreateRouteRequest.ItemRequest itemReq = request.getItems().get(i);

                String placeName = itemReq.getPlaceName();
                if (request.isDraft() && (placeName == null || placeName.trim().isEmpty())) {
                    placeName = "임시 지정 장소";
                }
                itemReq.setPlaceName(placeName);

                RouteItem item;
                if (itemReq.getId() != null && existingItemMap.containsKey(itemReq.getId())) {
                    item = existingItemMap.get(itemReq.getId());
                    item.update(itemReq);
                } else {
                    item = RouteItem.builder().route(route).build();
                    item.update(itemReq);
                }

                List<RouteItemImage> newImageList = new ArrayList<>();

                if (itemReq.getKeepImageUrls() != null) {
                    for (String fullUrl : itemReq.getKeepImageUrls()) {
                        String purePath = extractPathFromUrl(fullUrl);
                        newImageList.add(
                                RouteItemImage.builder()
                                        .imagePath(purePath)
                                        .routeItem(item)
                                        .build());
                    }
                }

                List<MultipartFile> newFilesForThisItem = filesByItemIdx.get(i);
                if (newFilesForThisItem != null) {
                    for (MultipartFile file : newFilesForThisItem) {
                        String path = fileStorageService.saveRouteItemImage(file);
                        newImageList.add(
                                RouteItemImage.builder().imagePath(path).routeItem(item).build());
                    }
                }

                if (item.getImages() == null) {
                    item.setImages(new ArrayList<>());
                }
                item.getImages().clear();
                item.getImages().addAll(newImageList);
                updatedItems.add(item);
            }
        }
        route.getRouteItems().clear();
        route.getRouteItems().addAll(updatedItems);
        integratedSearchRepository
                .findByDomainTypeAndDomainId("ROUTE", id)
                .ifPresentOrElse(
                        search -> {
                            search.updateFrom(route);
                            integratedSearchRepository.save(search);
                        },
                        () -> integratedSearchRepository.save(IntegratedSearch.from(route)));
        String msg = request.isDraft() ? "코스가 임시 저장 상태로 수정되었습니다." : "로컬 루트가 수정되었습니다.";
        return new RsData<>("200", msg, route.getId());
    }

    private String extractPathFromUrl(String url) {
        if (url == null || !url.contains("/images/")) return url;
        return url.substring(url.indexOf("/images/") + 8);
    }

    @Transactional
    public RsData<?> delete(Long id, Long userId) {
        Route route = routeRepository.findById(id).orElse(null);
        if (route == null) return new RsData<>("404", "로컬 루트를 찾을 수 없습니다.", null);
        boolean isAdmin = userService.findById(userId).isAdmin();
        if (!route.getUser().getId().equals(userId) && !isAdmin) {
            return new RsData<>("403", "삭제 권한이 없습니다.", null);
        }

        cleanupRelatedRoutePosts(id);

        try {
            if (route.getCoverImagePath() != null) {
                fileStorageService.deleteImage(route.getCoverImagePath());
            }
            if (route.getRouteItems() != null) {
                for (RouteItem item : route.getRouteItems()) {
                    if (item.getImages() != null) {
                        for (RouteItemImage img : item.getImages()) {
                            fileStorageService.deleteImage(img.getImagePath());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("파일 삭제 중 오류 발생: {}", e.getMessage());
        }
        routeItemLikeRepository.deleteByRouteId(id);
        bookMarkRepository.deleteByRouteId(id);
        routeLikeRepository.deleteByRouteId(id);
        routeRepository.delete(route);
        integratedSearchRepository.deleteByDomainTypeAndDomainId("ROUTE", id);
        return new RsData<>("200", "로컬 루트와 관련 파일이 모두 삭제되었습니다.", null);
    }

    private void cleanupRelatedRoutePosts(Long routeId) {
        List<Post> privateReviews = postRepository.findAllByRouteIdAndIsSharedFalse(routeId);
        deletePostsWithFiles(privateReviews);

        postRepository.anonymizeRouteReviews(routeId);
    }

    private void deletePostsWithFiles(List<Post> posts) {
        if (posts == null || posts.isEmpty()) return;

        for (Post post : posts) {
            if (post.getImagePaths() != null && !post.getImagePaths().isEmpty()) {
                fileStorageService.deleteImages(post.getImagePaths());
            }
            if (post.getVideoPaths() != null && !post.getVideoPaths().isEmpty()) {
                fileStorageService.deleteVideos(post.getVideoPaths());
            }
            postRepository.delete(post);
        }
    }

    @Transactional
    public RsData<Map<String, Object>> toggleLike(Long routeId, Long userId) {
        Route route = routeRepository.findById(routeId).orElse(null);
        if (route == null) return new RsData<>("404", "로컬 루트를 찾을 수 없습니다.", null);

        RouteLike routeLike =
                routeLikeRepository.findByRouteIdAndUserId(routeId, userId).orElse(null);

        if (routeLike == null) {
            routeLikeRepository.save(
                    RouteLike.builder()
                            .route(route)
                            .user(userService.findById(userId))
                            .isActive(true)
                            .build());
        } else {
            routeLike.toggle();
        }

        long likeCount = routeLikeRepository.countByRouteIdAndIsActiveTrue(routeId);
        boolean isLiked =
                routeLikeRepository.existsByRouteIdAndUserIdAndIsActiveTrue(routeId, userId);

        return new RsData<>(
                "200",
                "추천 상태가 변경되었습니다.",
                Map.of(
                        "isLiked", isLiked,
                        "likeCount", likeCount));
    }

    @Transactional
    public RsData<Map<String, Object>> toggleItemLike(Long routeItemId, Long userId) {
        Route route = routeRepository.findByRouteItemIdWithItems(routeItemId).orElse(null);
        if (route == null) {
            return new RsData<>("404", "해당 코스 아이템이 포함된 로컬 루트를 찾을 수 없습니다.", null);
        }

        RouteItem targetItem =
                route.getRouteItems().stream()
                        .filter(item -> item.getId().equals(routeItemId))
                        .findFirst()
                        .orElse(null);

        if (targetItem == null) {
            return new RsData<>("404", "해당 코스 아이템을 찾을 수 없습니다.", null);
        }

        RouteItemLike routeItemLike =
                routeItemLikeRepository
                        .findByRouteItemIdAndUserId(routeItemId, userId)
                        .orElse(null);

        if (routeItemLike == null) {
            routeItemLikeRepository.save(
                    RouteItemLike.builder()
                            .routeItem(targetItem)
                            .user(userService.findById(userId))
                            .isActive(true)
                            .build());
        } else {
            routeItemLike.toggle();
        }

        long likeCount = routeItemLikeRepository.countByRouteItemIdAndIsActiveTrue(routeItemId);
        boolean isLiked =
                routeItemLikeRepository.existsByRouteItemIdAndUserIdAndIsActiveTrue(
                        routeItemId, userId);

        return new RsData<>(
                "200",
                "세부 장소 추천 상태가 변경되었습니다.",
                Map.of(
                        "isLiked", isLiked,
                        "likeCount", likeCount));
    }

    public RsData<MultiRouteRecommendationResponse> getRecommendedRoutes(Long currentUserId) {
        List<Route> routes =
                routeRepository.findByIsDraftFalseAndStatus(Route.RouteStatus.APPROVED);

        Map<Long, Long> routeBookmarkCountMap =
                routes.stream()
                        .collect(
                                Collectors.toMap(
                                        Route::getId,
                                        route ->
                                                bookMarkRepository.countByRouteIdAndIsActiveTrue(
                                                        route.getId())));

        List<RouteListResponse> fullMappedRoutes =
                routes.stream()
                        .map(
                                route -> {
                                    Double avg = postService.getRouteAverageRating(route.getId());
                                    Long count = postService.getRouteReviewCount(route.getId());
                                    long likeCount =
                                            routeLikeRepository.countByRouteIdAndIsActiveTrue(
                                                    route.getId());

                                    boolean isLiked =
                                            currentUserId != null
                                                    && routeLikeRepository
                                                            .existsByRouteIdAndUserIdAndIsActiveTrue(
                                                                    route.getId(), currentUserId);

                                    boolean isBookmarked =
                                            currentUserId != null
                                                    && bookMarkRepository
                                                            .existsByRouteIdAndUserIdAndIsActiveTrue(
                                                                    route.getId(), currentUserId);

                                    var supporterOpt =
                                            supporterRepository.findByUserId(
                                                    route.getUser().getId());
                                    String userProfileUrl =
                                            supporterOpt
                                                    .map(
                                                            supporter ->
                                                                    fileStorageService
                                                                            .getProfileImageUrl(
                                                                                    supporter
                                                                                            .getProfileImageUrl()))
                                                    .orElse(null);

                                    RouteListResponse response =
                                            RouteListResponse.from(
                                                    route,
                                                    fileStorageService,
                                                    avg,
                                                    count,
                                                    likeCount,
                                                    isLiked,
                                                    isBookmarked,
                                                    userProfileUrl);

                                    response.setAuthorName(route.getUser().getNickname());

                                    return response;
                                })
                        .collect(Collectors.toList());

        List<RouteListResponse> byLikes =
                fullMappedRoutes.stream()
                        .sorted(
                                Comparator.comparing(RouteListResponse::getLikeCount)
                                        .reversed()
                                        .thenComparing(
                                                Comparator.comparing(RouteListResponse::getId)
                                                        .reversed()))
                        .limit(8)
                        .collect(Collectors.toList());

        List<RouteListResponse> byLatest =
                fullMappedRoutes.stream()
                        .sorted(Comparator.comparing(RouteListResponse::getId).reversed())
                        .limit(8)
                        .collect(Collectors.toList());

        List<RouteListResponse> byBookmarks =
                fullMappedRoutes.stream()
                        .sorted(
                                Comparator.comparing(
                                                (RouteListResponse r) ->
                                                        routeBookmarkCountMap.getOrDefault(
                                                                r.getId(), 0L))
                                        .reversed()
                                        .thenComparing(
                                                Comparator.comparing(RouteListResponse::getId)
                                                        .reversed()))
                        .limit(8)
                        .collect(Collectors.toList());

        List<RouteListResponse> byReviews =
                fullMappedRoutes.stream()
                        .sorted(
                                Comparator.comparing(RouteListResponse::getReviewCount)
                                        .reversed()
                                        .thenComparing(
                                                Comparator.comparing(RouteListResponse::getId)
                                                        .reversed()))
                        .limit(8)
                        .collect(Collectors.toList());

        List<RouteListResponse> byRatings =
                fullMappedRoutes.stream()
                        .sorted(
                                Comparator.comparing(
                                                RouteListResponse::getAverageRating,
                                                Comparator.nullsLast(Comparator.reverseOrder()))
                                        .thenComparing(
                                                Comparator.comparing(RouteListResponse::getId)
                                                        .reversed()))
                        .limit(8)
                        .collect(Collectors.toList());

        MultiRouteRecommendationResponse result =
                new MultiRouteRecommendationResponse(
                        byLikes, byLatest, byBookmarks, byReviews, byRatings);

        return new RsData<>("200", "다양한 기준으로 추천 코스 목록을 조회했습니다.", result);
    }

    public RsData<List<RouteListResponse>> getMyRoutes(Long userId) {
        List<Route> myRoutes = routeRepository.findByUserIdOrderByIdDesc(userId);

        List<RouteListResponse> responses =
                myRoutes.stream()
                        .map(
                                route -> {
                                    double avg = postService.getAverageRating(route.getId());
                                    long count = postService.getReviewCount(route.getId());
                                    long likeCount =
                                            routeLikeRepository.countByRouteIdAndIsActiveTrue(
                                                    route.getId());
                                    boolean isLiked =
                                            routeLikeRepository
                                                    .existsByRouteIdAndUserIdAndIsActiveTrue(
                                                            route.getId(), userId);

                                    boolean isBookmarked =
                                            userId != null
                                                    && bookMarkRepository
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

        return new RsData<>("200", "내 루트 목록 조회 성공", responses);
    }

    @Transactional(readOnly = true)
    public List<RouteListResponse.SitemapDto> getSitemapRouteList() {
        return routeRepository.findSitemapData();
    }

    @Transactional
    public void deleteRouteByAdmin(Long routeId, String reason) {
        Route route =
                routeRepository
                        .findById(routeId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.ROUTE_NOT_FOUND));

        User author = route.getUser();

        if (author != null) {
            notificationService.sendNotification(author, DomainType.ROUTE, "경로 삭제 알림", reason);
        }
        integratedSearchRepository.deleteByDomainTypeAndDomainId("ROUTE", routeId);

        routeItemLikeRepository.deleteByRouteId(routeId);
        bookMarkRepository.deleteByRouteId(routeId);
        routeLikeRepository.deleteByRouteId(routeId);
        routeRepository.delete(route);
        routeRepository.flush();
    }

    @Transactional(readOnly = true)
    public RsData<List<RouteListResponse>> getMyDraftRoutes(Long userId) {
        List<Route> drafts = routeRepository.findByUserIdAndIsDraftOrderByIdDesc(userId, true);

        List<RouteListResponse> responses =
                drafts.stream()
                        .map(
                                route -> {
                                    return RouteListResponse.from(
                                            route,
                                            fileStorageService,
                                            0.0,
                                            0L,
                                            0L,
                                            false,
                                            false,
                                            null);
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "임시 저장 목록 조회 성공", responses);
    }

    public Route findById(Long routeId) {
        return routeRepository
                .findById(routeId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.POST_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public RsData<List<RouteListResponse>> getAdminRoutesList(Route.RouteStatus status) {
        List<Route> routes;

        if (status != null) {
            routes = routeRepository.findByIsDraftFalseAndStatus(status);
        } else {
            routes = routeRepository.findByIsDraftFalse();
        }

        List<RouteListResponse> responses =
                routes.stream()
                        .map(
                                route -> {
                                    Double avg = postService.getRouteAverageRating(route.getId());
                                    Long count = postService.getRouteReviewCount(route.getId());
                                    long likeCount =
                                            routeLikeRepository.countByRouteIdAndIsActiveTrue(
                                                    route.getId());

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

                                    RouteListResponse response =
                                            RouteListResponse.from(
                                                    route,
                                                    fileStorageService,
                                                    avg,
                                                    count,
                                                    likeCount,
                                                    false,
                                                    false,
                                                    userProfileUrl);
                                    response.setAuthorName(route.getUser().getNickname());
                                    return response;
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "관리자용 코스 목록 조회를 완료했습니다.", responses);
    }

    @Transactional
    public RsData<?> updateRouteStatusByAdmin(
            Long routeId, Route.RouteStatus status, Long adminUserId) {
        User admin = userService.findById(adminUserId);
        if (!admin.isAdmin()) {
            return new RsData<>("403", "관리자 권한이 필요합니다.", null);
        }
        Route route = routeRepository.findById(routeId).orElse(null);
        if (route == null) {
            return new RsData<>("404", "로컬 루트를 찾을 수 없습니다.", null);
        }
        route.updateStatus(status);
        if (status == Route.RouteStatus.APPROVED) {
            integratedSearchRepository
                    .findByDomainTypeAndDomainId("ROUTE", routeId)
                    .ifPresentOrElse(
                            search -> {
                                search.updateFrom(route);
                                integratedSearchRepository.save(search);
                            },
                            () -> integratedSearchRepository.save(IntegratedSearch.from(route)));
        } else {
            integratedSearchRepository.deleteByDomainTypeAndDomainId("ROUTE", routeId);
        }

        return new RsData<>("200", "코스 상태가 성공적으로 변경되었습니다.", route.getStatus());
    }
}
