package com.mrpd.server.domain.translation.controller;

import com.mrpd.server.domain.translation.dto.TranslationRequest;
import com.mrpd.server.domain.translation.service.TranslationService;
import com.mrpd.server.domain.translation.service.RateLimitService; // 추가
import com.mrpd.server.global.exeption.ExceptionCode; // 추가
import io.github.bucket4j.Bucket; // 추가
import jakarta.servlet.http.HttpServletRequest; // 추가
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/translation")
@RequiredArgsConstructor
public class TranslationController {
    private final TranslationService translationService;
    private final RateLimitService rateLimitService;

    @PostMapping
    public ResponseEntity<Map<String, String>> getTranslation(
            @RequestBody TranslationRequest request,
            HttpServletRequest httpServletRequest) {

        String clientIp = httpServletRequest.getRemoteAddr();

        Bucket bucket = rateLimitService.resolveBucket(clientIp);

        if (bucket.tryConsume(1)) {
            String translated = translationService.translate(request.getText(), request.getTargetLang());
            return ResponseEntity.ok(Map.of("translatedText", translated));
        } else {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "요청 한도를 초과했습니다. 잠시 후 다시 시도해주세요."));
        }
    }
}