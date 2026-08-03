package com.mrpd.server.domain.localroute.controller;

import com.mrpd.server.domain.localroute.dto.request.CreateRouteRequest;
import com.mrpd.server.domain.localroute.dto.request.UpdateRouteStatusRequest;
import com.mrpd.server.domain.localroute.dto.response.MultiRouteRecommendationResponse;
import com.mrpd.server.domain.localroute.dto.response.RouteDetailResponse;
import com.mrpd.server.domain.localroute.dto.response.RouteListResponse;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.service.RouteService;
import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@Tag(name = "마이콧 로컬루트", description = "로컬루트 정보 관리 API")
@RestController
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
@Slf4j
public class RouteController {
    private final RouteService routeService;
    private final PostService postService;

    @Operation(
            summary = "로컬 루트 생성",
            description = "새로운 로컬 루트 정보를 등록합니다. 대표 이미지와 일정별 이미지를 포함할 수 있습니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "로컬 루트 생성 성공",
                        content = @Content(schema = @Schema(implementation = RsData.class))),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
                @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자"),
                @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
            })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> createRoute(
            @RequestPart("request") CreateRouteRequest request,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
            MultipartHttpServletRequest multiRequest,
            @CurrentUser SecurityUser user) {
        List<MultipartFile> itemImages = new ArrayList<>();
        Iterator<String> fileNames = multiRequest.getFileNames();

        while (fileNames.hasNext()) {
            String fileName = fileNames.next();
            if (fileName.startsWith("itemImages_")) {
                itemImages.addAll(multiRequest.getFiles(fileName));
            }
        }
        return routeService.create(request, coverImage, itemImages, user.getId());
    }

    @GetMapping("/my-drafts")
    public ResponseEntity<?> getMyDrafts(@CurrentUser SecurityUser user) {
        RsData<List<RouteListResponse>> result = routeService.getMyDraftRoutes(user.getId());
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "로컬 루트 상세 조회", description = "ID를 통해 특정 로컬 루트의 모든 상세 정보와 태그를 조회합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "조회 성공",
                        content = @Content(schema = @Schema(implementation = RsData.class))),
                @ApiResponse(responseCode = "404", description = "해당 ID의 코스를 찾을 수 없음")
            })
    @GetMapping("/{id}")
    public RsData<RouteDetailResponse> getDetail(
            @Parameter(description = "조회할 루트의 ID", example = "1") @PathVariable("id") Long id,
            @CurrentUser SecurityUser user) {
        Long currentUserId = (user != null) ? user.getId() : null;
        return routeService.getDetail(id, currentUserId);
    }

    @Operation(summary = "로컬 루트 목록 조회", description = "등록된 모든 로컬 루트 목록을 조회합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "조회 성공",
                        content = @Content(schema = @Schema(implementation = RsData.class))),
                @ApiResponse(responseCode = "404", description = "목록을 조회할 수 없음")
            })
    @GetMapping
    public RsData<Page<RouteListResponse>> getList(
            @Parameter(description = "필터링할 테마") @RequestParam(value = "theme", required = false)
                    Route.RouteTheme theme,
            @Parameter(description = "페이지 번호 (0부터 시작)")
                    @RequestParam(value = "page", defaultValue = "0")
                    int page,
            @Parameter(description = "한 페이지당 개수") @RequestParam(value = "size", defaultValue = "16")
                    int size,
            @CurrentUser SecurityUser user) {

        Long currentUserId = (user != null) ? user.getId() : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

        return routeService.getList(theme, currentUserId, pageable);
    }

    @Operation(summary = "로컬 루트 수정")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> updateRoute(
            @PathVariable("id") Long id,
            @RequestPart("request") CreateRouteRequest request,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
            MultipartHttpServletRequest multiRequest,
            @CurrentUser SecurityUser user) {
        List<MultipartFile> allItemImages = new ArrayList<>();
        Iterator<String> fileNames = multiRequest.getFileNames();
        while (fileNames.hasNext()) {
            String fileName = fileNames.next();
            if (fileName.startsWith("itemImages_")) {
                allItemImages.addAll(multiRequest.getFiles(fileName));
            }
        }
        return routeService.update(id, request, coverImage, allItemImages, user.getId());
    }

    @Operation(summary = "로컬 루트 삭제")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "삭제 성공"),
                @ApiResponse(responseCode = "403", description = "삭제 권한 없음"),
                @ApiResponse(responseCode = "404", description = "해당 루트를 찾을 수 없음")
            })
    @DeleteMapping("/{id}")
    public RsData<?> deleteRoute(
            @Parameter(description = "삭제할 루트의 ID") @PathVariable("id") Long id,
            @CurrentUser SecurityUser user) {
        return routeService.delete(id, user.getId());
    }

    @Operation(summary = "루트별 리뷰 조회", description = "특정 루트에 작성된 리뷰 목록을 가져옵니다.")
    @GetMapping("/{routeId}/reviews")
    public RsData<List<PostSummaryResponse>> getRouteReviews(@PathVariable Long routeId) {
        return postService.getReviewsByRoute(routeId);
    }

    @Operation(summary = "로컬 루트 좋아요(추천) 토글")
    @PostMapping("/{id}/like")
    public RsData<Map<String, Object>> toggleLike(
            @PathVariable("id") Long id, @CurrentUser SecurityUser user) {

        if (user == null) {
            return new RsData<>("401", "로그인이 필요합니다.", null);
        }

        return routeService.toggleLike(id, user.getId());
    }

    @Operation(summary = "로컬 루트 아이템 좋아요(추천) 토글")
    @PostMapping("/{id}/item/like")
    public RsData<Map<String, Object>> toggleItemLike(
            @PathVariable("id") Long id, @CurrentUser SecurityUser user) {

        if (user == null) {
            return new RsData<>("401", "로그인이 필요합니다.", null);
        }

        return routeService.toggleItemLike(id, user.getId());
    }

    @Operation(summary = "메인 홈 화면 좋아요 순 목록 (TOP 10)")
    @GetMapping("/recommend")
    public RsData<MultiRouteRecommendationResponse> getRecommendedRoutes(
            @CurrentUser SecurityUser user) {

        Long currentUserId = (user != null) ? user.getId() : null;
        return routeService.getRecommendedRoutes(currentUserId);
    }

    @Operation(summary = "내 루트 목록 조회", description = "로그인한 사용자가 작성한 루트 목록을 가져옵니다.")
    @GetMapping("/my-list")
    public RsData<List<RouteListResponse>> getMyRoutes(@CurrentUser SecurityUser user) {
        return routeService.getMyRoutes(user.getId());
    }

    @GetMapping("/sitemap")
    public RsData<List<RouteListResponse.SitemapDto>> getRoutesForSitemap() {
        return new RsData<>("200", "루트 사이트맵 데이터 조회 성공", routeService.getSitemapRouteList());
    }

    @Operation(summary = "관리자 로컬 루트 강제 삭제", description = "관리자가 사유를 입력하여 루트를 강제로 삭제합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "삭제 성공"),
                @ApiResponse(responseCode = "403", description = "권한 없음"),
                @ApiResponse(responseCode = "404", description = "해당 루트를 찾을 수 없음")
            })
    @DeleteMapping("/{id}/admin")
    public RsData<?> deleteRouteByAdmin(
            @Parameter(description = "삭제할 루트의 ID") @PathVariable("id") Long id,
            @RequestParam("reason") String reason,
            @CurrentUser SecurityUser user) {

        if (user == null
                || !user.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return new RsData<>("403", "관리자 권한이 필요합니다.", null);
        }

        routeService.deleteRouteByAdmin(id, reason);

        return new RsData<>("200", "관리자에 의해 루트가 삭제되었습니다.", null);
    }

    @Operation(
            summary = "관리자 전용 코스 목록 조회",
            description = "관리자가 상태(PAUSED, APPROVED 등)별 코스 목록을 조회합니다.")
    @GetMapping("/admin/list")
    public RsData<List<RouteListResponse>> getAdminRoutesList(
            @RequestParam(value = "status", required = false) Route.RouteStatus status,
            @CurrentUser SecurityUser user) {

        if (user == null
                || user.getAuthorities().stream()
                        .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return new RsData<>("403", "관리자 권한이 필요합니다.", null);
        }

        return routeService.getAdminRoutesList(status);
    }

    @Operation(summary = "관리자 로컬 루트 상태 변경", description = "관리자가 특정 코스의 상태(승인, 일시정지 등)를 변경합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "상태 변경 성공"),
                @ApiResponse(responseCode = "403", description = "관리자 권한 없음"),
                @ApiResponse(responseCode = "404", description = "해당 루트를 찾을 수 없음")
            })
    @PatchMapping("/{id}/status")
    public RsData<?> updateRouteStatus(
            @Parameter(description = "상태를 변경할 루트의 ID") @PathVariable("id") Long id,
            @RequestBody UpdateRouteStatusRequest request,
            @CurrentUser SecurityUser user) {

        if (user == null
                || user.getAuthorities().stream()
                        .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return new RsData<>("403", "관리자 권한이 필요합니다.", null);
        }

        if (request.getStatus() == null) {
            return new RsData<>("400", "변경할 상태값을 입력해주세요.", null);
        }

        return routeService.updateRouteStatusByAdmin(id, request.getStatus(), user.getId());
    }
}
