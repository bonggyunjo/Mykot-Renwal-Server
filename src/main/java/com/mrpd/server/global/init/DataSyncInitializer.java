package com.mrpd.server.global.init;

import com.mrpd.server.domain.search.service.IntegratedSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSyncInitializer implements CommandLineRunner {

    private final IntegratedSearchService searchService;

    @Override
    public void run(String... args) {
        log.info("시작: 통합 검색 데이터 전체 동기화를 진행");
        try {
            searchService.syncAllData();
            log.info("통합 검색 데이터 동기화 완료");
        } catch (Exception e) {
            log.error("데이터 동기화 중 문제가 발생했습니다: {}", e.getMessage());
        }
    }
}
