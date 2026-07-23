package com.mrpd.server.domain.verification.service;

import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import java.time.Duration;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.mrpd.server.global.util.EmailUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final EmailService emailService;
    private final StringRedisTemplate stringRedisTemplate;

    private static final String KEY_PREFIX = "verification:email:";
    private static final String VERIFIED_PREFIX = "verified:email:";
    private static final Duration CODE_EXPIRATION = Duration.ofMinutes(3);
    private static final Duration VERIFIED_EXPIRATION = Duration.ofMinutes(30);

    private final UserRepository userRepository;

    /** 6자리 랜덤 인증 코드를 생성합니다. */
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
     *
     * @param email 대상 이메일
     * @param type 요청 타입 (SIGNUP, RESET 등)
     */
    public RsData<?> sendVerificationCode(String email, String type) {
        String normalizedEmail = EmailUtils.normalizeEmail(email);

        if (!"SIGNUP".equalsIgnoreCase(type) && !userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessLogicException(ExceptionCode.USER_NOT_FOUND);
        }

        if ("SIGNUP".equalsIgnoreCase(type) && userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessLogicException(ExceptionCode.EMAIL_ALREADY_EXISTS);
        }

        String code = createCode();
        String key = KEY_PREFIX + normalizedEmail;

        stringRedisTemplate.opsForValue().set(key, code, CODE_EXPIRATION);
        log.info("인증 코드 Redis 저장: Key={}, Value={}", key, code);

        String subject = "[마이콧] 요청하신 인증 코드입니다.";
        String text = "인증 코드: " + code + "\n본 인증 코드는 3분간 유효합니다.";

        emailService.sendEmail(normalizedEmail, subject, text);
        return new RsData<>("201", "인증 메일이 발송되었습니다.");
    }

    /**
     * 제출된 이메일과 코드를 검증합니다.
     *
     * @param email 검증할 이메일
     * @param code 제출된 인증 코드
     * @return 인증 성공 여부 (예외 기반으로 변경)
     */
    public RsData<?> verifyCode(String email, String code) {
        String normalizedEmail = EmailUtils.normalizeEmail(email);
        String key = KEY_PREFIX + normalizedEmail;
        String redisCode = stringRedisTemplate.opsForValue().get(key);

        if (redisCode == null) {
            throw new BusinessLogicException(ExceptionCode.CODE_EXPIRED);
        }

        if (!redisCode.equals(code)) {
            throw new BusinessLogicException(ExceptionCode.CODE_MISMATCH);
        }

        stringRedisTemplate.delete(key);

        String verifiedKey = VERIFIED_PREFIX + normalizedEmail;
        stringRedisTemplate.opsForValue().set(verifiedKey, "true", VERIFIED_EXPIRATION);

        return new RsData<>("201", "인증되었습니다.");
    }

    /**
     * 이메일 인증이 완료되었는지 확인하고, 완료되었다면 해당 증명서를 파기합니다. (회원가입 시 사용)
     *
     * @param email 검증할 이메일
     */
    public void checkAndConsumeVerification(String email) {
        String normalizedEmail = EmailUtils.normalizeEmail(email);
        String verifiedKey = VERIFIED_PREFIX + normalizedEmail;
        String val = stringRedisTemplate.opsForValue().get(verifiedKey);
        if (val == null) {
            throw new BusinessLogicException(ExceptionCode.EMAIL_NOT_VERIFIED);
        }
        stringRedisTemplate.delete(verifiedKey);
    }
}
