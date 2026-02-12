package com.mrpd.server.domain.localroute.service;


import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.dto.request.CreateRouteRequest;
import com.mrpd.server.domain.localroute.entity.*;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RouteService {
    private final RouteRepository routeRepository;
    private final FileStorageService fileStorageService;
    private final UserService userService;


    @Transactional
    public RsData<?> create(CreateRouteRequest request, MultipartFile coverImage, List<MultipartFile> itemImages, Long userId) {

        String coverPath = (coverImage != null) ? fileStorageService.saveRouteCover(coverImage) : null;

        Route route = Route.builder()
                .title(request.getTitle())
                .coverImagePath(coverPath)
                .user(userService.findById(userId))
                .duration(request.getDuration())
                .transportation(request.getTransportation())
                .estimatedBudget(request.getEstimatedBudget())
                .introduction(request.getIntroduction())
                .build();

        List<RouteItem> items = new ArrayList<>();
        for (int i = 0; i < request.getItems().size(); i++) {
            CreateRouteRequest.ItemRequest itemReq = request.getItems().get(i);

            String itemImgPath = (itemImages != null && itemImages.size() > i)
                    ? fileStorageService.saveRouteItemImage(itemImages.get(i)) : null;

            RouteItem item = RouteItem.builder()
                    .route(route)
                    .placeName(itemReq.getPlaceName())
                    .zipNo(itemReq.getZipNo())
                    .roadAddr(itemReq.getRoadAddr())
                    .detailAddr(itemReq.getDetailAddr())
                    .latitude(itemReq.getLatitude())
                    .longitude(itemReq.getLongitude())
                    .sequence(itemReq.getSequence())
                    .visitTime(itemReq.getVisitTime() != null ? LocalTime.parse(itemReq.getVisitTime()) : null)
                    .transportMethod(itemReq.getTransportMethod())
                    .transportMemo(itemReq.getTransportMemo())
                    .content(itemReq.getContent())
                    .tip(itemReq.getTip())
                    .build();
            if (itemImgPath != null) {
                RouteItemImage itemImage = RouteItemImage.builder()
                        .imagePath(itemImgPath)
                        .routeItem(item)
                        .build();
                item.setImages(List.of(itemImage));
            }
            items.add(item);
        }
        route.setRouteItems(items);

        List<Route.RouteTag> routeTags = new ArrayList<>();

        if (request.getThemes() != null) {
            for (Route.RouteTheme theme : request.getThemes()) {
                route.addRouteTag(Route.RouteTag.builder()
                        .route(route)
                        .theme(theme)
                        .build());
            }
        }

        if (request.getTagNames() != null) {
            for (String tagName : request.getTagNames()) {
                route.addRouteTag(Route.RouteTag.builder()
                        .route(route)
                        .tagName(tagName)
                        .build());
            }
        }

        routeRepository.save(route);
        return new RsData<>("201", "로컬 루트가 등록되었습니다.", route.getId());
    }
}
