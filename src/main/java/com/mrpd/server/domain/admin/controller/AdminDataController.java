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

    @PostMapping("/fetch-food")
    public ResponseEntity<String> fetchFoodData(@RequestBody Map<String, String> body) {
        String adminKey = body.get("adminKey");
        apiDataService.validateAdminKey(adminKey);
        apiDataService.fetchAndSaveBusanFoodData();
        return ResponseEntity.ok(" 데이터 수집이 완료되었습니다.");
    }

    @PostMapping("/fetch-shopping")
    public ResponseEntity<String> fetchShoppingData(@RequestBody Map<String, String> body) {
        String adminKey = body.get("adminKey");
        apiDataService.validateAdminKey(adminKey);
        apiDataService.fetchAndSaveShoppingData();
        apiDataService.fetchAndSaveBusanShoppingTourApi();
        return ResponseEntity.ok("데이터 수집이 완료되었습니다.");
    }

    @PostMapping("/fetch-beauty")
    public ResponseEntity<String> fetchBeautyData(@RequestBody Map<String, String> body) {
        String adminKey = body.get("adminKey");
        apiDataService.validateAdminKey(adminKey);
        apiDataService.fetchAndSaveBusanBeautyData();
        apiDataService.fetchAndSaveBusanWellnessData();
        return ResponseEntity.ok("데이터 수집이 완료되었습니다.");
    }

    @PostMapping("/fetch-stay")
    public ResponseEntity<String> fetchStayData(@RequestBody Map<String, String> body) {
        String adminKey = body.get("adminKey");
        apiDataService.validateAdminKey(adminKey);
        apiDataService.fetchAndSaveBusanStayData();
        return ResponseEntity.ok("데이터 수집이 완료되었습니다.");
    }
}
