package com.mrpd.server.domain.tour.service;


import com.mrpd.server.domain.tour.entity.TourEvent;
import com.mrpd.server.domain.tour.repository.TourEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TourApiDataService {

    private final TourEventRepository repository;
    private final RestTemplate restTemplate;

    @Value("${api.service-key}")
    private String serviceKey;

    private final String SEARCH_URL = "http://apis.data.go.kr/B551011/PhotoGalleryService1/gallerySearchList1";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanPhotos() {
        try {
            URI uri = UriComponentsBuilder.fromUriString(SEARCH_URL)
                    .queryParam("serviceKey", serviceKey.trim())
                    .queryParam("numOfRows", 1000)
                    .queryParam("pageNo", 1)
                    .queryParam("MobileOS", "ETC")
                    .queryParam("MobileApp", "MyKotApp")
                    .queryParam("arrange", "A")
                    .queryParam("keyword", "부산")
                    .queryParam("_type", "json")
                    .encode()
                    .build()
                    .toUri();

            Map<String, Object> response = restTemplate.getForObject(uri, Map.class);

            Map<String, Object> resWrapper = (Map<String, Object>) response.get("response");
            Map<String, Object> body = (Map<String, Object>) resWrapper.get("body");
            Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");
            List<Map<String, Object>> items = (List<Map<String, Object>>) itemsMap.get("item");

            for (Map<String, Object> item : items) {
                String externalId = String.valueOf(item.get("galContentId"));
                if (repository.existsByExternalId(externalId)) continue;

                TourEvent tourEvent = TourEvent.builder()
                        .externalId(externalId)
                        .title(String.valueOf(item.get("galTitle")))
                        .imageUrl(String.valueOf(item.get("galWebImageUrl")))
                        .location(String.valueOf(item.get("galPhotographyLocation")))
                        .photographer(String.valueOf(item.get("galPhotographer")))
                        .eventMonth(String.valueOf(item.get("galPhotographyMonth")))
                        .searchKeywords(String.valueOf(item.get("galSearchKeyword")))
                        .build();

                repository.save(tourEvent);
            }
            log.info("부산 관광사진 데이터 동기화 완료");
        } catch (Exception e) {
            log.error("TourAPI 수집 중 오류 발생", e);
        }
    }

    @Scheduled(cron = "0 0 4 * * *")
    @Transactional
    public void scheduledFetchBusanRoutes() {
        log.info("정기 관광사진 데이터 수집 시작");
        fetchAndSaveBusanPhotos();
    }
}
