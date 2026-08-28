package com.mrpd.server.domain.translation.service;

import com.mrpd.server.domain.translation.entity.TranslationCache;
import com.mrpd.server.domain.translation.repository.TranslationCacheRepository;
import com.mrpd.server.global.exeption.ExceptionCode;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class TranslationService {

    private final TranslationCacheRepository repository;
    private final RestTemplate restTemplate;
    private final RomanizerService romanizerService;

    @Value("${google.api.key}")
    private String apiKey;

    public Map<String, String> translateNicknameBulk(List<String> nicknames, String targetLang) {
        if (nicknames == null || nicknames.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, String> resultMap = new HashMap<>();

        if ("ko".equalsIgnoreCase(targetLang)) {
            for (String nickname : nicknames) {
                if (nickname != null && !nickname.isBlank()) {
                    resultMap.put(nickname, nickname);
                }
            }
            return resultMap;
        }

        for (String nickname : nicknames) {
            if (nickname != null && !nickname.isBlank()) {
                String converted = romanizerService.convertToRoman(nickname);
                resultMap.put(nickname, converted);
            }
        }

        return resultMap;
    }

    /** 단일 텍스트 번역 */
    public String translate(String text, String targetLang) {
        if (text == null || text.isBlank()) return text;
        return translateBulk(Collections.singletonList(text), targetLang).getOrDefault(text, text);
    }

    /** 다중 텍스트 일괄 번역 (N+1 문제 해결) */
    public Map<String, String> translateBulk(List<String> texts, String targetLang) {

        if (texts == null || texts.isEmpty()) return Collections.emptyMap();

        // 🚀 [수정됨] 대상 언어가 한국어(ko)인 경우, 불필요한 구글 API 유료 호출을 방지하기 위해 원본 그대로 반환
        if ("ko".equalsIgnoreCase(targetLang)) {
            Map<String, String> resultMap = new HashMap<>();
            for (String text : texts) {
                if (text != null) {
                    resultMap.put(text, text);
                }
            }
            return resultMap;
        }

        Set<String> uniqueTexts = uniqueTexts(texts);
        Map<String, String> resultMap = new HashMap<>();

        List<TranslationCache> cachedItems =
                repository.findBySourceTextInAndTargetLang(uniqueTexts, targetLang);
        cachedItems.forEach(
                item ->
                        resultMap.put(
                                item.getSourceText(), unescapeBasicHtml(item.getTranslatedText())));

        List<String> missingTexts =
                uniqueTexts.stream()
                        .filter(text -> !resultMap.containsKey(text))
                        .collect(Collectors.toList());

        if (missingTexts.isEmpty()) return resultMap;

        int batchSize = 100;
        List<TranslationCache> newCaches = new ArrayList<>();

        for (int i = 0; i < missingTexts.size(); i += batchSize) {
            int end = Math.min(i + batchSize, missingTexts.size());
            List<String> batch = missingTexts.subList(i, end);

            List<String> batchResults = callGoogleApiBulk(batch, targetLang);

            for (int j = 0; j < batch.size(); j++) {
                String source = batch.get(j);
                String translated =
                        (batchResults != null && j < batchResults.size())
                                ? batchResults.get(j)
                                : source;

                resultMap.put(source, translated);

                if (!source.equals(translated)) {
                    newCaches.add(
                            TranslationCache.builder()
                                    .sourceText(source)
                                    .targetLang(targetLang)
                                    .translatedText(translated)
                                    .build());
                }
            }
        }

        if (!newCaches.isEmpty()) {
            repository.saveAll(newCaches);
        }

        Map<String, String> cleanResultMap = new HashMap<>();
        resultMap.forEach(
                (source, translated) -> {
                    cleanResultMap.put(source, unescapeBasicHtml(translated));
                });

        return cleanResultMap;
    }

    /** Google Translate API 실제 호출부 (예외 처리 강화) */
    private List<String> callGoogleApiBulk(List<String> texts, String targetLang) {
        if (apiKey == null || apiKey.isBlank()) {
            log.error(
                    "!!! [Translation Error] {}",
                    ExceptionCode.TRANSLATION_KEY_MISSING.getMessage());
            return Collections.emptyList();
        }

        String url = "https://translation.googleapis.com/language/translate/v2?key=" + apiKey;

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("q", texts);
        requestBody.put("target", targetLang);
        requestBody.put("format", "text");

        try {
            Map<String, Object> response = restTemplate.postForObject(url, requestBody, Map.class);

            if (response == null || !response.containsKey("data")) {
                log.error(
                        "!!! [Translation Error] {}",
                        ExceptionCode.TRANSLATION_API_ERROR.getMessage());
                return Collections.emptyList();
            }

            Map<String, Object> data = (Map<String, Object>) response.get("data");
            List<Map<String, Object>> translations =
                    (List<Map<String, Object>>) data.get("translations");

            return translations.stream()
                    .map(m -> m.get("translatedText").toString())
                    .collect(Collectors.toList());

        } catch (HttpClientErrorException e) {
            handleHttpClientError(e);
            return Collections.emptyList();

        } catch (HttpServerErrorException e) {
            log.error(
                    "!!! [Google API Server Error] {}: {}",
                    ExceptionCode.TRANSLATION_API_ERROR.getMessage(),
                    e.getStatusCode());
            return Collections.emptyList();

        } catch (ResourceAccessException e) {
            log.error("!!! [Translation Network Error] 구글 서버와 통신할 수 없습니다: {}", e.getMessage());
            return Collections.emptyList();

        } catch (Exception e) {
            log.error(
                    "!!! [Unknown Translation Error] {}: {}",
                    ExceptionCode.TRANSLATION_API_ERROR.getMessage(),
                    e.getMessage());
            return Collections.emptyList();
        }
    }

    private void handleHttpClientError(HttpClientErrorException e) {
        int statusCode = e.getStatusCode().value();

        if (statusCode == 401 || statusCode == 403) {
            log.error("!!! [Google API] {}", ExceptionCode.TRANSLATION_KEY_MISSING.getMessage());
        } else if (statusCode == 429) {
            log.error("!!! [Google API] {}", ExceptionCode.TRANSLATION_QUOTA_EXCEEDED.getMessage());
        } else {
            log.error(
                    "!!! [Google API] {}: {}",
                    ExceptionCode.TRANSLATION_BAD_REQUEST.getMessage(),
                    e.getResponseBodyAsString());
        }
    }

    private Set<String> uniqueTexts(List<String> texts) {
        return texts.stream()
                .filter(Objects::nonNull)
                .filter(t -> !t.isBlank())
                .collect(Collectors.toSet());
    }

    private String unescapeBasicHtml(String text) {
        if (text == null || text.isEmpty()) {
            System.out.println("========================wlrma ");
            System.out.println(text);
            System.out.println(text == null);
            System.out.println(text.isEmpty());
            return text;
        }
        return text.replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&#x2F;", "/")
                .replace("\r\n", "\n")
                .replace("\\n", "\n");
    }
}
