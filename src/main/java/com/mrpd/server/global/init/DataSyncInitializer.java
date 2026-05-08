package com.mrpd.server.global.init;

import com.mrpd.server.domain.search.service.IntegratedSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSyncInitializer implements CommandLineRunner {

    private final IntegratedSearchService searchService;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        Integer count =
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM integrated_search", Integer.class);

        if (count != null && count == 0) {
            log.info("통합 검색 데이터 최초 전체 동기화 진행");
            try {
                searchService.syncAllData();
                log.info("통합 검색 데이터 초기화 완료");
            } catch (Exception e) {
                log.error("데이터 동기화 중 문제가 발생했습니다: {}", e.getMessage());
            }
        } else {
            log.info("통합 검색 데이터가 이미 존재합니다. 전체 동기화를 건너뜁니다.");
        }
    }
}
