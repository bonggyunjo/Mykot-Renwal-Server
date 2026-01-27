package com.mrpd.server.domain.translation.service;

import com.mrpd.server.domain.translation.entity.TranslationCache;
import com.mrpd.server.domain.translation.repository.TranslationCacheRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TranslationService {

    private final TranslationCacheRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${google.api.key}")
    private String apiKey;

    public String translate(String text, String targetLang) {
        if (text == null || text.isBlank()) return text;
        return translateBulk(Collections.singletonList(text), targetLang).getOrDefault(text, text);
    }

    public Map<String, String> translateBulk(List<String> texts, String targetLang) {
        if (texts == null || texts.isEmpty()) return Collections.emptyMap();

        Set<String> uniqueTexts = new HashSet<>(texts);
        Map<String, String> resultMap = new HashMap<>();

        List<TranslationCache> cachedItems = repository.findBySourceTextInAndTargetLang(uniqueTexts, targetLang);
        cachedItems.forEach(item -> resultMap.put(item.getSourceText(), item.getTranslatedText()));

        List<String> missingTexts = uniqueTexts.stream()
                .filter(text -> !resultMap.containsKey(text))
                .toList();

        if (missingTexts.isEmpty()) return resultMap;

        List<String> translatedResults = callGoogleApiBulk(missingTexts, targetLang);

        List<TranslationCache> newCaches = new ArrayList<>();
        for (int i = 0; i < missingTexts.size(); i++) {
            String source = missingTexts.get(i);
            String translated = (i < translatedResults.size()) ? translatedResults.get(i) : source;

            resultMap.put(source, translated);
            if (!source.equals(translated)) {
                newCaches.add(TranslationCache.builder()
                        .sourceText(source)
                        .targetLang(targetLang)
                        .translatedText(translated)
                        .build());
            }
        }

        if (!newCaches.isEmpty()) {
            repository.saveAll(newCaches);
        }

        return resultMap;
    }

    private List<String> callGoogleApiBulk(List<String> texts, String targetLang) {
        String url = "https://translation.googleapis.com/language/translate/v2?key=" + apiKey;

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("q", texts);
        requestBody.put("target", targetLang);

        try {
            Map<String, Object> response = restTemplate.postForObject(url, requestBody, Map.class);
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            List<Map<String, Object>> translations = (List<Map<String, Object>>) data.get("translations");

            return translations.stream()
                    .map(m -> m.get("translatedText").toString())
                    .toList();
        } catch (Exception e) {
            log.error("!!! 구글 API 일괄 호출 에러: {}", e.getMessage());
            return texts;
        }
    }
}