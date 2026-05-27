package com.mrpd.server.domain.bookmark.controller;

import com.mrpd.server.domain.bookmark.service.BookMarkService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@Tag(name = "여행 경로 북마크", description = "여행 경로 북마크 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/routes")
public class RouteBookMarkController {

    private final BookMarkService bookMarkService;

    @Operation(
            summary = "여행 경로 북마크 토글",
            description = "특정 여행 경로에 대한 북마크를 추가하거나 취소합니다.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "북마크 토글 성공"),
                    @ApiResponse(responseCode = "404", description = "여행 경로를 찾을 수 없음"),
                    @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @PostMapping("/{routeId}/bookmark")
    public RsData<?> createRouteBookMark(
            @Parameter(description = "여행 경로 ID", required = true, example = "1")
            @PathVariable("routeId") Long routeId,
            @CurrentUser SecurityUser securityUser) {

        return bookMarkService.toggleRouteBookMark(routeId, securityUser.getId());
    }

    @Operation(summary = "내 여행 경로 북마크 목록 조회", description = "내가 북마크한 여행 경로들을 페이징하여 조회합니다.")
    @GetMapping("/me/bookmarks")
    public RsData<?> getMyRouteBookmarks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser SecurityUser securityUser) {

        Pageable pageable = PageRequest.of(page - 1, size);
        return bookMarkService.getMyRouteBookmarks(securityUser.getId(), pageable);
    }
}