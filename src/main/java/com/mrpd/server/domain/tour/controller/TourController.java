package com.mrpd.server.domain.tour.controller;

import com.mrpd.server.domain.friends.service.ApiDataService;
import com.mrpd.server.domain.tour.dto.response.TourFoodResponse;
import com.mrpd.server.domain.tour.dto.response.TourInfoOfficeResponse;
import com.mrpd.server.domain.tour.dto.response.TourPhotoResponse;
import com.mrpd.server.domain.tour.dto.response.TourPlaceResponse;
import com.mrpd.server.domain.tour.repository.TourFoodRepository;
import com.mrpd.server.domain.tour.repository.TourInfoOfficeRepository;
import com.mrpd.server.domain.tour.repository.TourPhotoRepository;
import com.mrpd.server.domain.tour.repository.TourPlaceRepository;
import com.mrpd.server.domain.tour.service.TourApiDataService;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "마이콧 관광정보", description = "관광정보 관리 API")
@RestController
@RequestMapping("/api/v1/tour")
@RequiredArgsConstructor
public class TourController {

    private final TourApiDataService tourApiDataService;
    private final ApiDataService apiDataService;
    private final TourPhotoRepository tourEventRepository;
    private final TourPlaceRepository tourPlaceRepository;
    private final TourInfoOfficeRepository tourInfoOfficeRepository;
    private final TourFoodRepository tourFoodRepository;

    @Operation(summary = "관광 데이터 수집", description = "타입(PHOTO/PLACE/INFO/FOOD)에 따라 데이터를 수집합니다.")
    @PostMapping("/fetch")
    public ResponseEntity<String> fetchTourData(@RequestBody Map<String, String> body) {
        String adminKey = body.get("adminKey");
        String type = body.get("type");

        try {
            apiDataService.validateAdminKey(adminKey);

            if ("PHOTO".equals(type)) {
                tourApiDataService.fetchAndSaveBusanPhotos();
                return ResponseEntity.ok("사진 데이터 수집 완료");
            } else if ("PLACE".equals(type)) {
                tourApiDataService.fetchAndSaveTourPlaces();
                tourApiDataService.fetchFestivalsForCurrentYear();
                return ResponseEntity.ok("관광지/축제 데이터 수집 완료");
            } else if ("INFO".equals(type)) {
                tourApiDataService.fetchAndSaveInfoOffices();
                return ResponseEntity.ok("안내소 데이터 수집 완료");
            } else if ("FOOD".equals(type)) {
                tourApiDataService.fetchAndSaveBusanFoods();
                return ResponseEntity.ok("「2026 부산의 맛」 미식 가이드 데이터 수집 완료");
            }

            return ResponseEntity.badRequest().body("올바르지 않은 수집 타입입니다.");

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("수집 중 오류 발생: " + e.getMessage());
        }
    }

    @Operation(summary = "관광공사 사진 조회", description = "등록된 관광공사 사진 목록을 조회합니다.")
    @GetMapping("/photos")
    public RsData<PagedModel<TourPhotoResponse>> getPhotos(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String gugun,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<TourPhotoResponse> eventPage;

        if (keyword != null && !keyword.trim().isEmpty() && !keyword.equals("undefined")) {
            eventPage =
                    tourEventRepository
                            .findByTitleContainingOrAddr1Containing(keyword, keyword, pageable)
                            .map(TourPhotoResponse::from);
        } else if (gugun != null && !gugun.trim().isEmpty() && !gugun.equals("undefined")) {
            eventPage =
                    tourEventRepository
                            .findPhotosByGugun(gugun, pageable)
                            .map(TourPhotoResponse::from);
        } else {
            eventPage = tourEventRepository.findAll(pageable).map(TourPhotoResponse::from);
        }
        return new RsData<>("200", "성공", new PagedModel<>(eventPage));
    }

    @Operation(summary = "관광명소 및 행사 조회", description = "등록된 관광명소 및 행사 목록을 페이징 조회합니다.")
    @GetMapping("/places")
    public RsData<PagedModel<TourPlaceResponse>> getPlaces(
            @RequestParam(name = "type", defaultValue = "12") String contentTypeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String gugun,
            @RequestParam(name = "keyword", required = false) String keyword) {

        String currentDate =
                java.time.LocalDate.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));

        Sort sort =
                contentTypeId.equals("15")
                        ? Sort.by(Sort.Direction.ASC, "eventStartDate")
                        : Sort.by(Sort.Direction.ASC, "id");

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<TourPlaceResponse> places;

        if (keyword != null && !keyword.trim().isEmpty() && !keyword.equals("undefined")) {
            places =
                    tourPlaceRepository
                            .findByContentTypeIdAndTitleContainingOrContentTypeIdAndAddr1Containing(
                                    contentTypeId, keyword, contentTypeId, keyword, pageable)
                            .map(TourPlaceResponse::from);
        } else if (gugun != null
                && !gugun.trim().isEmpty()
                && !gugun.equals("undefined")
                && contentTypeId.equals("12")) {
            places =
                    tourPlaceRepository
                            .findPlacesByGugun(contentTypeId, gugun, pageable)
                            .map(TourPlaceResponse::from);
        } else if (contentTypeId.equals("15")) {
            places =
                    tourPlaceRepository
                            .findByContentTypeIdAndEventEndDateGreaterThanEqual(
                                    contentTypeId, currentDate, pageable)
                            .map(TourPlaceResponse::from);
        } else {
            places =
                    tourPlaceRepository
                            .findByContentTypeId(contentTypeId, pageable)
                            .map(TourPlaceResponse::from);
        }

        return new RsData<>("200", "조회 성공", new PagedModel<>(places));
    }

    @Operation(summary = "부산의 맛 맛집 조회", description = "발간된 2026 부산의 맛 미식 가이드 상점 목록을 페이징 조회합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "조회 성공",
                        content = @Content(schema = @Schema(implementation = RsData.class))),
                @ApiResponse(responseCode = "404", description = "목록을 조회할 수 없음")
            })
    @GetMapping("/foods")
    public RsData<PagedModel<TourFoodResponse>> getFoods(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String gugun,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "16") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<TourFoodResponse> foodPage;

        if (keyword != null && !keyword.trim().isEmpty() && !keyword.equals("undefined")) {
            foodPage =
                    tourFoodRepository
                            .findByMainTitleContainingOrItemcntntsContaining(
                                    keyword, keyword, pageable)
                            .map(TourFoodResponse::new);
        } else if (gugun != null && !gugun.trim().isEmpty() && !gugun.equals("undefined")) {
            foodPage =
                    tourFoodRepository.findFoodsByGugun(gugun, pageable).map(TourFoodResponse::new);
        } else {
            foodPage = tourFoodRepository.findAll(pageable).map(TourFoodResponse::new);
        }

        return new RsData<>("200", "조회 성공", new PagedModel<>(foodPage));
    }

    @Operation(summary = "관광안내소 전체 조회", description = "등록된 전체 관광안내소 리스트를 반환합니다. (구군 필터 지원)")
    @GetMapping("/info")
    public ResponseEntity<List<TourInfoOfficeResponse>> getAllOffices(
            @RequestParam(required = false) String gugun) {
        List<TourInfoOfficeResponse> offices;

        if (gugun != null && !gugun.trim().isEmpty() && !gugun.equals("undefined")) {
            offices =
                    tourInfoOfficeRepository
                            .findInfoOfficesByGugun(gugun, PageRequest.of(0, 100))
                            .stream()
                            .map(TourInfoOfficeResponse::from)
                            .collect(Collectors.toList());
        } else {
            offices =
                    tourInfoOfficeRepository.findAll().stream()
                            .map(TourInfoOfficeResponse::from)
                            .collect(Collectors.toList());
        }

        return ResponseEntity.ok(offices);
    }
}
