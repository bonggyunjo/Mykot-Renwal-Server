package com.mrpd.server.domain.admin.controller;

import com.mrpd.server.domain.friends.service.ApiDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/data")
@RequiredArgsConstructor
public class AdminDataController {
    private final ApiDataService apiDataService;

    @GetMapping("/fetch-food")
    public ResponseEntity<String> fetchFoodData() {
        apiDataService.fetchAndSaveBusanFoodData();
        return ResponseEntity.ok("Redtable API 데이터 수집이 시작되었습니다. 서버 로그를 확인하세요.");
    }

    @GetMapping("/fetch-shopping")
    public ResponseEntity<String> fetchShoppingData() {
        apiDataService.fetchAndSaveHaeundaeShoppingData();
        return ResponseEntity.ok("Redtable API 데이터 수집이 시작되었습니다. 서버 로그를 확인하세요.");
    }

    @GetMapping("/fetch-beauty")
    public ResponseEntity<String> fetchBeautyData() {
        apiDataService.fetchAndSaveBusanBeautyData();
        return ResponseEntity.ok("Redtable API 데이터 수집이 시작되었습니다. 서버 로그를 확인하세요.");
    }
}
