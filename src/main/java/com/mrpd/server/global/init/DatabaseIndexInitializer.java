package com.mrpd.server.global.init;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class DatabaseIndexInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        try {
            String checkIndexSql =
                    "SELECT COUNT(1) FROM information_schema.statistics "
                            + "WHERE table_schema = DATABASE() "
                            + "AND table_name = 'integrated_search' "
                            + "AND index_name = 'idx_integrated_search_text'";

            Integer count = jdbcTemplate.queryForObject(checkIndexSql, Integer.class);

            if (count != null && count == 0) {
                jdbcTemplate.execute(
                        "ALTER TABLE integrated_search ADD FULLTEXT INDEX idx_integrated_search_text (search_text)");
                log.info("Full-Text 인덱스 생성 완료.");
            } else {
                log.info("Full-Text 인덱스가 이미 존재하여 생성을 건너뜁니다.");
            }
        } catch (Exception e) {
            log.error("Full-Text 인덱스 처리 중 오류 발생: {}", e.getMessage());
        }

        checkWordLengthSettings();
    }

    private void checkWordLengthSettings() {
        try {
            String query = "SHOW VARIABLES LIKE 'innodb_ft_min_token_size'";

            jdbcTemplate.query(
                    query,
                    rs -> {
                        if (rs.next()) {
                            int minLen = rs.getInt("Value");
                            if (minLen > 2) {
                                log.error(
                                        "경고: DB 설정 'innodb_ft_min_token_size'가 {}입니다. {}글자 미만 검색이 제한될 수 있습니다.",
                                        minLen,
                                        minLen);
                            }
                        }
                    });
        } catch (Exception e) {
            log.warn("DB 설정값을 확인하는 중 오류가 발생했습니다.");
        }
    }
}
