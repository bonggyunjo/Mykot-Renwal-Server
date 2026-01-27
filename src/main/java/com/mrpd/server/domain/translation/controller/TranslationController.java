package com.mrpd.server.domain.translation.controller;

import com.mrpd.server.domain.translation.dto.TranslationRequest;
import com.mrpd.server.domain.translation.service.TranslationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/translation")
@RequiredArgsConstructor
public class TranslationController {
    private final TranslationService translationService;

    @PostMapping
    // 리턴 타입을 ResponseEntity<Map<String, String>>으로 변경
    public ResponseEntity<Map<String, String>> getTranslation(@RequestBody TranslationRequest request) {
        System.out.println(">>> 번역 요청 도달: " + request.getText()); // 로그 확인용

        String translated = translationService.translate(request.getText(), request.getTargetLang());

        // JSON 형태로 반환 {"translatedText": "..."}
        return ResponseEntity.ok(Map.of("translatedText", translated));
    }
}

