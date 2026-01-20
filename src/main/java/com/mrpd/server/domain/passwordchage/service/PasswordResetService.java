package com.mrpd.server.domain.passwordchage.service;

import com.mrpd.server.domain.passwordchage.dto.request.PasswordResetConfirmRequest;
import com.mrpd.server.domain.passwordchage.dto.request.PasswordResetRequest;
import com.mrpd.server.domain.passwordchage.dto.response.PasswordResetTokenResponse;
import com.mrpd.server.domain.passwordchage.entity.PasswordReset;
import com.mrpd.server.domain.passwordchage.repository.PasswordResetRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.domain.verification.service.EmailService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private static final long TOKEN_EXPIRATION_MINUTES = 30L;
    private static final String RESET_PATH = "/password/reset";

    private final PasswordResetRepository passwordResetRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${custom.site.frontUrl}")
    private String frontUrl;

    /**
     * 비밀번호 재설정 토큰을 생성합니다.
     *
     * @param request 이메일 정보
     * @return 생성된 토큰과 만료 시간
     */
    @Transactional
    public RsData<PasswordResetTokenResponse> createPasswordResetToken(
            PasswordResetRequest request) {
        User user =
                userRepository
                        .findByEmail(request.getEmail())
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        passwordResetRepository.deleteAllByUser(user);

        PasswordReset passwordReset =
                passwordResetRepository.save(
                        PasswordReset.builder()
                                .user(user)
                                .token(UUID.randomUUID().toString())
                                .expiresAt(
                                        LocalDateTime.now().plusMinutes(TOKEN_EXPIRATION_MINUTES))
                                .used(false)
                                .build());

        String resetLink = buildResetLink(passwordReset.getToken());
        sendResetEmail(user, resetLink, passwordReset.getExpiresAt());

        log.info(
                "Password reset token issued for userId={}, email={}",
                user.getId(),
                user.getEmail());

        return new RsData<>(
                "200",
                "비밀번호 재설정 링크가 이메일로 발송되었습니다.",
                new PasswordResetTokenResponse(
                        passwordReset.getToken(), passwordReset.getExpiresAt()));
    }

    /**
     * 토큰을 검증하고 비밀번호를 재설정합니다.
     *
     * @param request 토큰과 변경할 비밀번호
     * @return 처리 결과
     */
    @Transactional
    public RsData<?> resetPassword(PasswordResetConfirmRequest request) {
        PasswordReset passwordReset =
                passwordResetRepository
                        .findByTokenAndUsedFalse(request.getToken())
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.PASSWORD_RESET_TOKEN_NOT_FOUND));

        if (passwordReset.getExpiresAt().isBefore(LocalDateTime.now())) {
            passwordReset.setUsed(true);
            passwordResetRepository.save(passwordReset);
            throw new BusinessLogicException(ExceptionCode.PASSWORD_RESET_TOKEN_EXPIRED);
        }

        User user = passwordReset.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        passwordReset.setUsed(true);

        userRepository.save(user);
        passwordResetRepository.save(passwordReset);

        log.info("Password reset success for userId={}", user.getId());

        return new RsData<>("200", "비밀번호가 성공적으로 변경되었습니다.");
    }

    private String buildResetLink(String token) {
        String base = frontUrl != null ? frontUrl : "";
        return base + RESET_PATH + "?token=" + token;
    }

    private void sendResetEmail(User user, String resetLink, LocalDateTime expiresAt) {
        String subject = "[MyKot] 비밀번호 재설정 안내";
        String body =
                String.format(
                        "안녕하세요, %s님.%n%n아래 링크를 클릭하여 비밀번호를 재설정해주세요.%n링크는 %d분 동안만 유효합니다.%n%n%s%n%n감사합니다.",
                        user.getNickname(), TOKEN_EXPIRATION_MINUTES, resetLink);
        emailService.sendEmail(user.getEmail(), subject, body);
    }
}
