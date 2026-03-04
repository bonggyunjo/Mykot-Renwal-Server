package com.mrpd.server.domain.tour.controller;

import com.mrpd.server.domain.friends.service.ApiDataService;
import com.mrpd.server.domain.tour.dto.response.TourEventResponse;
import com.mrpd.server.domain.tour.entity.TourEvent;
import com.mrpd.server.domain.tour.repository.TourEventRepository;
import com.mrpd.server.domain.tour.service.TourApiDataService;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "마이콧 관광정보", description = "관광정보 관리 API")
@RestController
@RequestMapping("/api/v1/tour")
@RequiredArgsConstructor
public class TourController {

    private final TourApiDataService tourApiDataService;
    private final ApiDataService apiDataService;
    private final TourEventRepository tourEventRepository;

    @Operation(summary = "관광공사 사진 등록", description = "관광공사 사진 api를 불러옵니다.")
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "등록 성공",
                            content = @Content(schema = @Schema(implementation = RsData.class))),
            })
    @PostMapping("/fetch-tour-photos")
    public ResponseEntity<String> fetchTourEvents(@RequestBody Map<String, String> body) {
        String adminKey = body.get("adminKey");
        apiDataService.validateAdminKey(adminKey);
        tourApiDataService.fetchAndSaveBusanPhotos();
        return ResponseEntity.ok("부산 관광사진 및 축제 데이터 수집이 완료되었습니다.");
    }

    @Operation(summary = "관광공사 사진 조회", description = "등록된 관광공사 사진 목록을 조회합니다.")
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "조회 성공",
                            content = @Content(schema = @Schema(implementation = RsData.class))),
                    @ApiResponse(responseCode = "404", description = "목록을 조회할 수 없음")
            })
    @GetMapping("/main")
    public RsData<List<TourEventResponse>> getMainTourEvents() {
        List<TourEventResponse> events = tourEventRepository.findTop100ByOrderByIdAsc()
                .stream()
                .map(TourEventResponse::new)
                .toList();
        return new RsData<>("200", "성공", events);
    }

    @GetMapping("/photos")
    public RsData<PagedModel<TourEventResponse>> getPhotos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TourEventResponse> eventPage = tourEventRepository.findAll(pageable)
                .map(TourEventResponse::new);
        return new RsData<>("200", "성공", new PagedModel<>(eventPage));
    }
}
