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
        connectionFactory.getConnection().serverCommands().flushAll();
        System.out.println("Redis 기존 세션 데이터가 성공적으로 초기화되었습니다.");
    }
}
