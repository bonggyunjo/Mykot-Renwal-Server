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
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "여행 친구 북마크", description = "여행 친구 북마크 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/supporters")
public class SupporterBookMarkController {

    private final BookMarkService bookMarkService;

    @Operation(summary = "여행 친구 북마크 토글", description = "특정 여행친구에 대한 북마크를 추가하거나 취소합니다.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "북마크 토글 성공"),
                    @ApiResponse(responseCode = "404", description = "여행 친구 찾을 수 없음"),
                    @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자")
            })
    @PostMapping("/{mateId}/bookmark")
    public RsData<?> createRouteBookMark(
            @Parameter(description = "여행 친구 ID", required = true, example = "1")
            @PathVariable("mateId")
            Long mateId,
            @CurrentUser SecurityUser securityUser) {

        return bookMarkService.toggleMateBookMark(mateId, securityUser.getId());
    }

    @Operation(summary = "내가 좋아요한 여행친구 목록 조회", description = "마이페이지에서 사용자가 좋아요한 여행친구 목록을 반환합니다.")
    @GetMapping("/me/bookmarks")
    public RsData<Map<String, Object>> getMyLikedMates(
            @CurrentUser SecurityUser user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page - 1, size);
        return bookMarkService.getMyLikedMates(user.getId(), pageable);
    }
}
