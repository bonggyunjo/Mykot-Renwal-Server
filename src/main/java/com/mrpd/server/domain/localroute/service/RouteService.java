package com.mrpd.server.domain.localroute.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.dto.request.CreateRouteRequest;
import com.mrpd.server.domain.localroute.dto.response.RecommendationResponse;
import com.mrpd.server.domain.localroute.dto.response.RouteDetailResponse;
import com.mrpd.server.domain.localroute.dto.response.RouteListResponse;
import com.mrpd.server.domain.localroute.entity.*;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    @Transactional
    public RsData<?> create(
            CreateRouteRequest request,
            MultipartFile coverImage,
            List<MultipartFile> itemImages,
            Long userId) {

        String coverPath =
                (coverImage != null) ? fileStorageService.saveRouteCover(coverImage) : null;

        Route route =
                Route.builder()
                        .title(request.getTitle())
                        .coverImagePath(coverPath)
                        .user(userService.findById(userId))
                        .duration(request.getDuration())
                        .transportation(request.getTransportation())
                        .estimatedBudget(request.getEstimatedBudget())
                        .introduction(request.getIntroduction())
                        .targetCompanion(request.getTargetCompanion())
                        .targetStay(request.getTargetStay())
                        .targetPriority(request.getTargetPriority())
                        .targetType(request.getTargetType())
                        .build();

        route.updateTargetStayFromDuration();

        List<RouteItem> items = new ArrayList<>();
        for (int i = 0; i < request.getItems().size(); i++) {
            CreateRouteRequest.ItemRequest itemReq = request.getItems().get(i);

            String itemImgPath =
                    (itemImages != null && itemImages.size() > i)
                            ? fileStorageService.saveRouteItemImage(itemImages.get(i))
                            : null;

            RouteItem item =
                    RouteItem.builder()
                            .route(route)
                            .placeName(itemReq.getPlaceName())
                            .zipNo(itemReq.getZipNo())
                            .roadAddr(itemReq.getRoadAddr())
                            .detailAddr(itemReq.getDetailAddr())
                            .latitude(itemReq.getLatitude())
                            .longitude(itemReq.getLongitude())
                            .sequence(itemReq.getSequence())
                            .visitTime(
                                    itemReq.getVisitTime() != null
                                            ? LocalTime.parse(itemReq.getVisitTime())
                                            : null)
                            .transportMethod(itemReq.getTransportMethod())
                            .transportMemo(itemReq.getTransportMemo())
                            .content(itemReq.getContent())
                            .tip(itemReq.getTip())
                            .build();
            if (itemImgPath != null) {
                RouteItemImage itemImage =
                        RouteItemImage.builder().imagePath(itemImgPath).routeItem(item).build();
                item.setImages(List.of(itemImage));
            }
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
        return new RsData<>("201", "로컬 루트가 등록되었습니다.", route.getId());
    }

    public RsData<RouteDetailResponse> getDetail(Long id) {
        Route route = routeRepository.findById(id).orElse(null);

        if (route == null) {
            return new RsData<>("404", "로컬 루트를 찾을 수 없습니다.", null);
        }

        RouteDetailResponse response = RouteDetailResponse.from(route, fileStorageService);

        return new RsData<>("200", "코스 상세 정보를 조회했습니다.", response);
    }

    public RsData<List<RouteListResponse>> getList(Route.RouteTheme theme) {
        List<Route> routes =
                (theme != null)
                        ? routeRepository.findByRouteTagsTheme(theme)
                        : routeRepository.findAll();

        List<RouteListResponse> responses =
                routes.stream()
                        .map(route -> RouteListResponse.from(route, fileStorageService))
                        .collect(Collectors.toList());

        return new RsData<>("200", "코스 목록을 조회했습니다.", responses);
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
        if (!route.getUser().getId().equals(userId))
            return new RsData<>("403", "수정 권한이 없습니다.", null);

        route.updateInfo(
                request.getTitle(),
                request.getDuration(),
                request.getTransportation(),
                request.getEstimatedBudget(),
                request.getIntroduction());

        route.setTargetCompanion(request.getTargetCompanion());
        route.setTargetPriority(request.getTargetPriority());
        route.setTargetType(request.getTargetType());
        route.updateTargetStayFromDuration();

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

        List<String> oldImagePaths =
                route.getRouteItems().stream()
                        .map(
                                item ->
                                        (item.getImages() != null && !item.getImages().isEmpty())
                                                ? item.getImages().get(0).getImagePath()
                                                : null)
                        .collect(Collectors.toList());

        route.getRouteItems().clear();

        for (int i = 0; i < request.getItems().size(); i++) {
            CreateRouteRequest.ItemRequest itemReq = request.getItems().get(i);
            MultipartFile currentFile =
                    (itemImages != null && itemImages.size() > i) ? itemImages.get(i) : null;
            String itemImgPath = null;
            if (currentFile != null && !currentFile.isEmpty() && currentFile.getSize() > 0) {
                itemImgPath = fileStorageService.saveRouteItemImage(currentFile);
            } else {
                if (oldImagePaths.size() > i) {
                    itemImgPath = oldImagePaths.get(i);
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
                            .sequence(itemReq.getSequence())
                            .visitTime(
                                    itemReq.getVisitTime() != null
                                            ? LocalTime.parse(itemReq.getVisitTime())
                                            : null)
                            .transportMethod(itemReq.getTransportMethod())
                            .transportMemo(itemReq.getTransportMemo())
                            .content(itemReq.getContent())
                            .tip(itemReq.getTip())
                            .build();

            if (itemImgPath != null) {
                RouteItemImage itemImage =
                        RouteItemImage.builder().imagePath(itemImgPath).routeItem(item).build();
                item.setImages(List.of(itemImage));
            }
            route.getRouteItems().add(item);
        }
        return new RsData<>("200", "로컬 루트가 수정되었습니다.", route.getId());
    }

    @Transactional
    public RsData<?> delete(Long id, Long userId) {
        Route route = routeRepository.findById(id).orElse(null);
        if (route == null) return new RsData<>("404", "로컬 루트를 찾을 수 없습니다.", null);
        if (!route.getUser().getId().equals(userId))
            return new RsData<>("403", "삭제 권한이 없습니다.", null);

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
        routeRepository.delete(route);

        return new RsData<>("200", "로컬 루트와 관련 파일이 모두 삭제되었습니다.", null);
    }

    public RsData<RecommendationResponse> getIntegratedRecommendations(
            Route.Companion companion,
            Route.TravelStay stay,
            Route.TravelPriority priority,
            Route.TravelType travelType,
            Route.Transportation transportation) {

        List<Route> routes =
                routeRepository.findRecommendedRoutes(
                        companion, stay, priority, travelType, transportation);
        List<RouteListResponse> routeResponses =
                routes.stream()
                        .map(route -> RouteListResponse.from(route, fileStorageService))
                        .toList();

        RecommendationResponse result = new RecommendationResponse(routeResponses);
        return new RsData<>("200", "추천 정보를 성공적으로 조회했습니다.", result);
    }
}
