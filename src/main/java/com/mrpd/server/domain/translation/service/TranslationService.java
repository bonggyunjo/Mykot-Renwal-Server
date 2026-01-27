package com.mrpd.server.domain.translation.service;

import com.mrpd.server.domain.translation.entity.TranslationCache;
import com.mrpd.server.domain.translation.repository.TranslationCacheRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // 로그를 위한 어노테이션 추가
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Slf4j // 로그 기능을 활성화합니다.
@Service
@RequiredArgsConstructor
public class TranslationService {

    private final TranslationCacheRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${google.api.key}")
    private String apiKey;

    public String translate(String text, String targetLang) {
        if (text == null || text.isBlank()) {
            log.warn("번역할 텍스트가 비어있습니다.");
            return text;
        }

        log.info(">>> 번역 요청 시작 - 원문: [{}], 대상언어: [{}]", text, targetLang);

        // 1. DB 캐시 확인
        Optional<TranslationCache> cached = repository.findBySourceTextAndTargetLang(text, targetLang);

        if (cached.isPresent()) {
            log.info(">>> [Cache Hit] DB 사전에서 결과를 찾았습니다: {}", cached.get().getTranslatedText());
            return cached.get().getTranslatedText();
        }

        // 2. 캐시 미스 시 구글 API 호출
        log.info(">>> [Cache Miss] 구글 API 호출을 시도합니다.");
        String translated = callGoogleApi(text, targetLang);

        // 3. 호출 성공 시 DB 저장
        if (!translated.equals(text)) {
            log.info(">>> 번역 성공! 결과를 DB에 저장합니다: {}", translated);
            repository.save(TranslationCache.builder()
                    .sourceText(text)
                    .targetLang(targetLang)
                    .translatedText(translated)
                    .build());
        } else {
            log.error(">>> 번역 실패 혹은 원문과 동일한 결과가 반환되었습니다.");
        }

        return translated;
    }

    private String callGoogleApi(String text, String targetLang) {
        // API 키가 제대로 로드되었는지 확인 (앞 4자리만 출력)
        if (apiKey == null || apiKey.isBlank()) {
            log.error("!!! 구글 API 키가 설정되지 않았습니다 (application.yml 확인 필요) !!!");
            return text;
        }

        String maskedKey = apiKey.substring(0, 4) + "****";
        String url = "https://translation.googleapis.com/language/translate/v2?key=" + apiKey;

        log.info(">>> 호출 URL: https://translation.googleapis.com/... (Key: {})", maskedKey);

        Map<String, Object> request = new HashMap<>();
        request.put("q", text);
        request.put("target", targetLang);

        try {
            log.info(">>> 구글 API 요청 전송 중...");
            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

            if (response == null || !response.containsKey("data")) {
                log.error(">>> 구글 API로부터 빈 응답을 받았습니다.");
                return text;
            }

            Map<String, Object> data = (Map<String, Object>) response.get("data");
            List<Map<String, Object>> translations = (List<Map<String, Object>>) data.get("translations");
            String result = translations.get(0).get("translatedText").toString();

            log.info(">>> 구글 API 응답 성공: {}", result);
            return result;

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            log.error("!!! 구글 API 호출 중 클라이언트 에러 발생 (4xx) !!!");
            log.error("상태 코드: {}", e.getStatusCode());
            log.error("에러 본문: {}", e.getResponseBodyAsString());
            return text;
        } catch (Exception e) {
            log.error("!!! 구글 API 호출 중 예상치 못한 에러 발생 !!!");
            log.error("에러 메시지: {}", e.getMessage());
            e.printStackTrace();
            return text;
        }
    }
}