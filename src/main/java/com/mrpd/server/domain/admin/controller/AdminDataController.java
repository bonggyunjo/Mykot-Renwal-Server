package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.admin.dto.request.AdminDeleteRequest;
import com.mrpd.server.domain.friends.service.ApiDataService;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.global.rsdata.RsData;

import jakarta.validation.Valid;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/data")
@RequiredArgsConstructor
public class AdminDataController {
    private final ApiDataService apiDataService;
    private final PostService postService;

    @PostMapping("/fetch")
    public ResponseEntity<String> fetchFoodData(@RequestBody Map<String, String> body) {
        String adminKey = body.get("adminKey");
        apiDataService.validateAdminKey(adminKey);
        apiDataService.fetchAndSaveBusanFoodData();
        apiDataService.fetchAndSaveBusanFoodTourApi();
        apiDataService.fetchAndSaveShoppingData();
        apiDataService.fetchAndSaveBusanShoppingTourApi();
        apiDataService.fetchAndSaveBusanBeautyData();
        apiDataService.fetchAndSaveBusanWellnessData();
        apiDataService.fetchAndSaveBusanStayData();
        return ResponseEntity.ok(" 데이터 수집이 완료되었습니다.");
    }


    @PatchMapping("/posts/{postId}/delete")
    public RsData<Void> deletePostByAdmin(
        @PathVariable Long postId,
        @RequestBody @Valid AdminDeleteRequest request) {
            postService.deletePostByAdmin(postId, request.getReason());
            
            return new RsData<>("200", "게시글이 성공적으로 삭제되었습니다.", null);
        }
}
