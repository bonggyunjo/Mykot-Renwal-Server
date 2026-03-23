package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.friends.service.ApiDataService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/data")
@RequiredArgsConstructor
public class AdminDataController {
    private final ApiDataService apiDataService;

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
}
