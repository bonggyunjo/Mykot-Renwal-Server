package com.mrpd.server.domain.verification.service;


import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final EmailService emailService;
    private final StringRedisTemplate stringRedisTemplate;

    private static final String KEY_PREFIX = "verification:email:";
    private static final Duration CODE_EXPIRATION = Duration.ofMinutes(5); // 5분

    private final UserRepository userRepository;


    /**
     * 6자리 랜덤 인증 코드를 생성합니다.
     */
    private String createCode() {
        int leftLimit = 48; // number '0'
        int rightLimit = 122; // alphabet 'z'
        int targetStringLength = 6;
        Random random = new Random();

        return random.ints(leftLimit, rightLimit + 1)
                .filter(i -> (i <= 57 || i >= 65) && (i <= 90 | i >= 97))
                .limit(targetStringLength)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }

    /**
     * 인증 코드를 생성하고, Redis에 저장한 뒤, 이메일로 발송합니다.
     * @param email 대상 이메일
     */
    public RsData<?> sendVerificationCode(String email) {

        if (!userRepository.existsByEmail(email)) {
            throw new BusinessLogicException(ExceptionCode.USER_NOT_FOUND); // "가입되지 않은 이메일입니다" 에러 발생
        }

        String code = createCode();
        String key = KEY_PREFIX + email;

        // 1. Redis에 코드 저장 (5분 TTL)
        stringRedisTemplate.opsForValue().set(key, code, CODE_EXPIRATION);
        log.info("인증 코드 Redis 저장: Key={}, Value={}", key, code);

        // 2. 이메일 발송
        String subject = "[인증] 요청하신 인증 코드입니다.";
        String text = "인증 코드: " + code + "\n본 인증 코드는 5분간 유효합니다.";

        emailService.sendEmail(email, subject, text);
        return new RsData<>("201","인증 메일이 발송되었습니다.");
    }

    /**
     * 제출된 이메일과 코드를 검증합니다.
     * @param email 검증할 이메일
     * @param code  제출된 인증 코드
     * @return 인증 성공 여부 (예외 기반으로 변경)
     */
    public RsData<?> verifyCode(String email, String code) {
        String key = KEY_PREFIX + email;
        String redisCode = stringRedisTemplate.opsForValue().get(key);

        // 1순위: 코드 만료 또는 부재 (get 결과가 null)
        if (redisCode == null) {
            throw new BusinessLogicException(ExceptionCode.CODE_EXPIRED);
        }

        // 2순위: 코드 불일치
        if (!redisCode.equals(code)) {
            throw new BusinessLogicException(ExceptionCode.CODE_MISMATCH);
        }

        // 3순위: 인증 성공 (코드 재사용 방지를 위해 즉시 삭제)
        stringRedisTemplate.delete(key); //
        return new RsData<>("201", "인증되었습니다.");
    }

}
