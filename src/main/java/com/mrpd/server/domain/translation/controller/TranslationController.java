package com.mrpd.server.domain.translation.controller;

import com.mrpd.server.domain.translation.dto.TranslationRequest;
import com.mrpd.server.domain.translation.service.TranslationService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/translation")
@RequiredArgsConstructor
public class TranslationController {
    private final TranslationService translationService;

    @PostMapping
    public ResponseEntity<Map<String, String>> getTranslation(
            @RequestBody TranslationRequest request) {
        System.out.println(">>> 번역 요청 도달: " + request.getText());

        String translated =
                translationService.translate(request.getText(), request.getTargetLang());

        return ResponseEntity.ok(Map.of("translatedText", translated));
    }
}
