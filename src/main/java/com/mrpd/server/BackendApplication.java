package com.mrpd.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Spring Boot 메인 애플리케이션 클래스
 *
 * <p>애플리케이션의 진입점입니다.
 *
 * <p>주요 기능:
 *
 * <ul>
 *   <li>@EnableJpaAuditing: JPA Auditing 기능 활성화 (createdAt, modifiedAt 자동 관리)
 *   <li>@EnableScheduling: 스케줄링 기능 활성화
 * </ul>
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class BackendApplication {

    /**
     * 애플리케이션을 실행하는 메인 메서드
     *
     * @param args 커맨드 라인 인자
     */
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
  