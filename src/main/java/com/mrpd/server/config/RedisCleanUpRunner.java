package com.mrpd.server.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisCleanUpRunner implements CommandLineRunner {

    private final RedisConnectionFactory connectionFactory;

    @Override
    public void run(String... args) throws Exception {
        /**
         서버 시작 시 Redis의 모든 데이터를 비웁니다 (세션 불일치 에러 해결용)
         */
        connectionFactory.getConnection().serverCommands().flushAll();
        System.out.println("🚀 [Redis] 기존 세션 데이터가 성공적으로 초기화되었습니다.");
    }
}