package com.mrpd.server.domain.tour.service;

import com.mrpd.server.domain.tour.entity.TourFood;
import com.mrpd.server.domain.tour.entity.TourInfoOffice;
import com.mrpd.server.domain.tour.entity.TourPhoto;
import com.mrpd.server.domain.tour.entity.TourPlace;
import com.mrpd.server.domain.tour.repository.TourFoodRepository;
import com.mrpd.server.domain.tour.repository.TourInfoOfficeRepository;
import com.mrpd.server.domain.tour.repository.TourPhotoRepository;
import com.mrpd.server.domain.tour.repository.TourPlaceRepository;
import com.mrpd.server.domain.translation.service.TranslationService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
@Slf4j
public class TourApiDataService {

    private final TourPhotoRepository repository;
    private final RestTemplate restTemplate;
    private final TourPlaceRepository tourPlaceRepository;
    private final TranslationService translationService;
    private final TourFoodRepository tourFoodRepository;

    @Value("${public-api.busan-food.service-key}")
    private String foodServiceKey;

    @Value("${public-api.busan-food.url}")
    private String foodApiUrl;

    @Value("${api.service-key}")
    private String serviceKey;

    @Transactional
    public void fetchTourDataByType(String type) {
        if (type.equals("PHOTO")) {
            fetchAndSaveBusanPhotos();
        } else if (type.equals("PLACE")) {
            fetchAndSaveTourPlaces();
        } else if (type.equals("FOOD")) {
            fetchAndSaveBusanFoods();
        }
    }

    private String stripHtml(String html) {
        if (html == null || html.isBlank()) return "";
        return html.replaceAll("<[^>]*>", " ")
                .replaceAll("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    @Transactional
    public void fetchAndSaveBusanFoods() {
        log.info("「2026 부산의 맛」 데이터 수집 시도...");

        // 1. 엔드포인트 설정 (브라우저에서 확인된 정확한 주소)
        String baseUrl = "http://apis.data.go.kr/6260000/FoodService/getFoodKr";

        URI uri =
                UriComponentsBuilder.fromHttpUrl(baseUrl)
                        .queryParam("serviceKey", foodServiceKey)
                        .queryParam("pageNo", 1)
                        .queryParam("numOfRows", 100)
                        .build(true)
                        .toUri();

        try {
            // 2. XML 응답을 String으로 받음
            String xmlBody = restTemplate.getForObject(uri, String.class);

            // 3. XML 파싱 (XmlMapper 사용)
            com.fasterxml.jackson.dataformat.xml.XmlMapper xmlMapper =
                    new com.fasterxml.jackson.dataformat.xml.XmlMapper();
            // XML 구조는 <response> 태그가 최상위임
            Map<String, Object> responseMap = xmlMapper.readValue(xmlBody, Map.class);

            // 4. 구조 분석: <response> -> <body> -> <items> -> <item>
            // 브라우저 XML 구조:
            // <response><header>...</header><body><items><item>...</item></items></body></response>
            Map<String, Object> body = (Map<String, Object>) responseMap.get("body");
            Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");

            // 데이터가 0건일 경우 방어
            if (itemsMap == null || itemsMap.get("item") == null) {
                log.info("수집할 데이터가 없습니다.");
                return;
            }

            Object itemsObj = itemsMap.get("item");
            List<Map<String, Object>> items =
                    (itemsObj instanceof List)
                            ? (List<Map<String, Object>>) itemsObj
                            : List.of((Map<String, Object>) itemsObj);

            log.info("데이터 적재 시작, 건수: {}", items.size());
            tourFoodRepository.deleteAllInBatch();

            for (Map<String, Object> item : items) {
                // XML에서는 태그명이 대문자로 들어옴
                TourFood food =
                        TourFood.builder()
                                .ucSeq(
                                        item.get("UC_SEQ") != null
                                                ? Long.valueOf(String.valueOf(item.get("UC_SEQ")))
                                                : null)
                                .mainTitle(String.valueOf(item.get("MAIN_TITLE")))
                                .gunguName(
                                        item.get("GUGUN_NM") != null
                                                ? String.valueOf(item.get("GUGUN_NM"))
                                                : "")
                                .mainImgNormal(
                                        item.get("MAIN_IMG_NORMAL") != null
                                                ? String.valueOf(item.get("MAIN_IMG_NORMAL"))
                                                : "")
                                .lng(item.get("LNG") != null ? String.valueOf(item.get("LNG")) : "")
                                .lat(item.get("LAT") != null ? String.valueOf(item.get("LAT")) : "")
                                .mainBhf(stripHtml(String.valueOf(item.get("MAIN_BHF"))))
                                .rprsMenu(
                                        item.get("RPRS_MENU") != null
                                                ? String.valueOf(item.get("RPRS_MENU"))
                                                : "")
                                .itemcntnts(
                                        item.get("ITEMCNTNTS") != null
                                                ? String.valueOf(item.get("ITEMCNTNTS"))
                                                : "")
                                .usageDayWeekAndTime(
                                        item.get("USAGE_DAY_WEEK_AND_TIME") != null
                                                ? String.valueOf(
                                                        item.get("USAGE_DAY_WEEK_AND_TIME"))
                                                : "")
                                .build();
                tourFoodRepository.save(food);
            }
            log.info("데이터 적재 완료!");

        } catch (Exception e) {
            log.error("XML 파싱 또는 API 호출 에러: ", e);
            throw new BusinessLogicException(ExceptionCode.API_EXECUTION_FAILED);
        }
    }

    private final String SEARCH_URL =
            "http://apis.data.go.kr/B551011/PhotoGalleryService1/gallerySearchList1";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanPhotos() {
        int pageNo = 1;
        int numOfRows = 100;
        int totalCount = -1;
        boolean isFirstTime = repository.count() == 0;
        int consecutiveDuplicateCount = 0;
        final int DUPLICATE_THRESHOLD = 10;

        try {
            while (totalCount == -1 || (pageNo - 1) * numOfRows < totalCount) {
                URI uri =
                        UriComponentsBuilder.fromUriString(SEARCH_URL)
                                .queryParam("serviceKey", serviceKey.trim())
                                .queryParam("numOfRows", numOfRows)
                                .queryParam("pageNo", pageNo)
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
                if (totalCount == -1) {
                    totalCount = Integer.parseInt(String.valueOf(body.get("totalCount")));
                }
                Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");
                if (itemsMap == null || itemsMap.get("item") == null) break;
                List<Map<String, Object>> items = (List<Map<String, Object>>) itemsMap.get("item");

                for (Map<String, Object> item : items) {
                    String externalId = String.valueOf(item.get("galContentId"));
                    if (repository.existsByExternalId(externalId)) {
                        if (!isFirstTime && ++consecutiveDuplicateCount >= DUPLICATE_THRESHOLD) {
                            log.info("관광사진 업데이트 조기 종료");
                            return;
                        }
                        continue;
                    }
                    consecutiveDuplicateCount = 0;

                    TourPhoto tourEvent =
                            TourPhoto.builder()
                                    .externalId(externalId)
                                    .title(String.valueOf(item.get("galTitle")))
                                    .imageUrl(String.valueOf(item.get("galWebImageUrl")))
                                    .addr1(String.valueOf(item.get("galPhotographyLocation")))
                                    .photographer(String.valueOf(item.get("galPhotographer")))
                                    .eventMonth(String.valueOf(item.get("galPhotographyMonth")))
                                    .searchKeywords(String.valueOf(item.get("galSearchKeyword")))
                                    .build();

                    repository.save(tourEvent);
                }
                pageNo++;
                Thread.sleep(150);
            }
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

    private final String LIST_URL = "http://apis.data.go.kr/B551011/KorService2/areaBasedList2";
    private final String COMMON_URL = "http://apis.data.go.kr/B551011/KorService2/detailCommon2";
    private final String INTRO_URL = "http://apis.data.go.kr/B551011/KorService2/detailIntro2";

    @Transactional
    public void fetchTourPlaces() {
        List<String> targetTypes = List.of("12");
        for (String typeId : targetTypes) {
            processTypeCollection(typeId);
        }
    }

    @Transactional
    public void fetchAndSaveTourPlaces() {
        List<String> targetTypes = List.of("12");
        for (String typeId : targetTypes) {
            processTypeCollection(typeId);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processTypeCollection(String typeId) {
        int pageNo = 1;
        while (true) {
            try {
                URI uri =
                        UriComponentsBuilder.fromUriString(LIST_URL)
                                .queryParam("serviceKey", serviceKey.trim())
                                .queryParam("numOfRows", 100)
                                .queryParam("pageNo", pageNo)
                                .queryParam("MobileOS", "ETC")
                                .queryParam("MobileApp", "MyKotApp")
                                .queryParam("lDongRegnCd", "26")
                                .queryParam("contentTypeId", typeId)
                                .queryParam("arrange", "R")
                                .queryParam("_type", "json")
                                .encode()
                                .build()
                                .toUri();

                Map<String, Object> response = restTemplate.getForObject(uri, Map.class);
                List<Map<String, Object>> items = extractItems(response);

                if (items == null || items.isEmpty()) break;

                for (Map<String, Object> item : items) {
                    saveIndividualPlace(item, typeId);
                    Thread.sleep(500);
                }

                log.info("typeId: {} 페이지: {} 수집 완료", typeId, pageNo);
                pageNo++;
            } catch (Exception e) {
                log.error("{} 타입 페이지 {} 수집 중 오류: {}", typeId, pageNo, e.getMessage());
                throw new RuntimeException("수집 실패", e);
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveIndividualPlace(Map<String, Object> item, String typeId) {
        String contentId = String.valueOf(item.get("contentid"));
        String newModifiedTime = String.valueOf(item.get("modifiedtime"));

        Optional<TourPlace> existingPlaceOpt = tourPlaceRepository.findByContentId(contentId);

        if (existingPlaceOpt.isPresent()) {
            TourPlace existingPlace = existingPlaceOpt.get();

            if (newModifiedTime != null
                    && !newModifiedTime.equals(existingPlace.getModifiedTime())) {
                log.info("데이터 변경 감지: {}", contentId);
                try {
                    Map<String, Object> commonInfo = fetchCommonInfo(contentId);
                    Map<String, Object> introInfo = fetchIntroInfo(contentId, typeId);
                    String cleanOverview = stripHtml(String.valueOf(commonInfo.get("overview")));

                    existingPlace.update(
                            String.valueOf(item.get("title")),
                            String.valueOf(item.get("addr1")),
                            newModifiedTime,
                            cleanOverview,
                            String.valueOf(introInfo.get("parking")),
                            String.valueOf(introInfo.get("restdate")));
                    Thread.sleep(300);
                } catch (Exception e) {
                    log.warn("데이터 갱신 실패 (contentId: {}): {}", contentId, e.getMessage());
                }
            }
            return;
        }

        try {
            String firstImage =
                    (item.get("firstimage") != null) ? String.valueOf(item.get("firstimage")) : "";
            if (firstImage.trim().isEmpty()) return;

            Map<String, Object> commonInfo = fetchCommonInfo(contentId);
            Map<String, Object> introInfo = fetchIntroInfo(contentId, typeId);
            String cleanOverview = stripHtml(String.valueOf(commonInfo.get("overview")));

            TourPlace place =
                    TourPlace.builder()
                            .contentId(contentId)
                            .contentTypeId(typeId)
                            .title(String.valueOf(item.get("title")))
                            .addr1(String.valueOf(item.get("addr1")))
                            .zipcode(String.valueOf(item.get("zipcode")))
                            .mapx(String.valueOf(item.get("mapx")))
                            .mapy(String.valueOf(item.get("mapy")))
                            .tel(String.valueOf(item.get("tel")))
                            .firstImage(firstImage)
                            .modifiedTime(newModifiedTime)
                            .overview(cleanOverview)
                            .parking(String.valueOf(introInfo.get("parking")))
                            .restDate(String.valueOf(introInfo.get("restdate")))
                            .build();

            tourPlaceRepository.save(place);
            Thread.sleep(300);

        } catch (Exception e) {
            log.warn("아이템 저장 실패 (contentId: {}): {}", contentId, e.getMessage());
        }
    }

    private List<Map<String, Object>> extractItems(Map<String, Object> response) {
        if (response == null) return List.of();
        Map<String, Object> res = (Map<String, Object>) response.get("response");
        if (res == null) res = (Map<String, Object>) response.get("getInfoOfficeKr");
        if (res == null) return List.of();

        Map<String, Object> body = (Map<String, Object>) res.get("body");
        if (body == null) return List.of();

        Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");
        if (itemsMap == null || itemsMap.get("item") == null) return List.of();

        Object itemObj = itemsMap.get("item");
        if (itemObj instanceof List) {
            return (List<Map<String, Object>>) itemObj;
        } else if (itemObj instanceof Map) {
            return List.of((Map<String, Object>) itemObj);
        }

        return List.of();
    }

    private Map<String, Object> fetchCommonInfo(String contentId) {
        URI uri =
                UriComponentsBuilder.fromUriString(COMMON_URL)
                        .queryParam("serviceKey", serviceKey.trim())
                        .queryParam("MobileOS", "ETC")
                        .queryParam("MobileApp", "MyKotApp")
                        .queryParam("contentId", contentId)
                        .queryParam("_type", "json")
                        .build()
                        .toUri();

        Map<String, Object> response = restTemplate.getForObject(uri, Map.class);
        List<Map<String, Object>> items = extractItems(response);
        return items != null && !items.isEmpty() ? items.get(0) : Map.of();
    }

    private Map<String, Object> fetchIntroInfo(String contentId, String contentTypeId) {
        URI uri =
                UriComponentsBuilder.fromUriString(INTRO_URL)
                        .queryParam("serviceKey", serviceKey.trim())
                        .queryParam("MobileOS", "ETC")
                        .queryParam("MobileApp", "MyKotApp")
                        .queryParam("contentId", contentId)
                        .queryParam("contentTypeId", contentTypeId)
                        .queryParam("_type", "json")
                        .build()
                        .toUri();

        Map<String, Object> response = restTemplate.getForObject(uri, Map.class);
        List<Map<String, Object>> items = extractItems(response);
        return items != null && !items.isEmpty() ? items.get(0) : Map.of();
    }

    @Transactional
    public void fetchFestivalsForCurrentYear() {
        java.time.LocalDate now = java.time.LocalDate.now();
        int currentYear = now.getYear();
        String currentYearStart = currentYear + "0101";
        String currentYearEnd = currentYear + "1231";
        int pageNo = 1;
        int numOfRows = 100;
        int totalCount = -1;

        boolean isFirstTime = tourPlaceRepository.count() == 0;
        int consecutiveDuplicateCount = 0;
        final int DUPLICATE_THRESHOLD = 5;

        try {
            while (totalCount == -1 || (pageNo - 1) * numOfRows < totalCount) {
                URI uri =
                        UriComponentsBuilder.fromUriString(
                                        "http://apis.data.go.kr/B551011/KorService2/searchFestival2")
                                .queryParam("serviceKey", serviceKey.trim())
                                .queryParam("numOfRows", numOfRows)
                                .queryParam("pageNo", pageNo)
                                .queryParam("MobileOS", "ETC")
                                .queryParam("MobileApp", "MyKotApp")
                                .queryParam("lDongRegnCd", "26")
                                .queryParam("eventStartDate", currentYearStart)
                                .queryParam("eventEndDate", currentYearEnd)
                                .queryParam("_type", "json")
                                .encode()
                                .build()
                                .toUri();

                Map<String, Object> response = restTemplate.getForObject(uri, Map.class);
                if (totalCount == -1) {
                    Map<String, Object> res = (Map<String, Object>) response.get("response");
                    Map<String, Object> body = (Map<String, Object>) res.get("body");
                    totalCount = Integer.parseInt(String.valueOf(body.get("totalCount")));
                    log.info("{}년 부산 축제 총 개수: {}", currentYear, totalCount);
                }
                List<Map<String, Object>> items = extractItems(response);
                if (items.isEmpty()) break;

                for (Map<String, Object> item : items) {
                    String contentId = String.valueOf(item.get("contentid"));
                    if (tourPlaceRepository.existsByContentId(contentId)) {
                        if (!isFirstTime && ++consecutiveDuplicateCount >= DUPLICATE_THRESHOLD) {
                            log.info("축제 데이터 업데이트 조기 종료");
                            return;
                        }
                        continue;
                    }
                    consecutiveDuplicateCount = 0;
                    Map<String, Object> commonInfo = fetchCommonInfo(contentId);
                    Map<String, Object> introInfo = fetchIntroInfo(contentId, "15");

                    String firstImage =
                            (item.get("firstimage") != null)
                                    ? String.valueOf(item.get("firstimage"))
                                    : "";
                    if (firstImage.isEmpty()) continue;

                    TourPlace festival =
                            TourPlace.builder()
                                    .contentId(contentId)
                                    .contentTypeId("15")
                                    .title(String.valueOf(item.get("title")))
                                    .addr1(String.valueOf(item.get("addr1")))
                                    .firstImage(firstImage)
                                    .mapx(String.valueOf(item.get("mapx")))
                                    .mapy(String.valueOf(item.get("mapy")))
                                    .eventStartDate(String.valueOf(item.get("eventstartdate")))
                                    .eventEndDate(String.valueOf(item.get("eventenddate")))
                                    .overview(String.valueOf(commonInfo.get("overview")))
                                    .modifiedTime(String.valueOf(item.get("modifiedtime")))
                                    .bookingPlace(String.valueOf(introInfo.get("bookingplace")))
                                    .useTimeFestival(
                                            String.valueOf(introInfo.get("usetimefestival")))
                                    .build();

                    tourPlaceRepository.save(festival);
                }
                log.info("2026년 부산 축제 데이터 수집 완료");
                pageNo++;
                Thread.sleep(200);
            }
        } catch (Exception e) {
            log.error("축제 데이터 수집 에러", e);
        }
    }

    @Scheduled(cron = "0 0 5 1 * *")
    @Transactional
    public void scheduledPlaceAndFestivalTask() {
        log.info("매월 1일 정기 관광지 및 축제 데이터 수집 시작");
        fetchTourDataByType("PLACE");
    }

    private final TourInfoOfficeRepository infoOfficeRepository;
    private final String INFO_OFFICE_URL =
            "http://apis.data.go.kr/6260000/InfoOfficeService/getInfoOfficeKr";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveInfoOffices() {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(INFO_OFFICE_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("numOfRows", 100)
                            .queryParam("pageNo", 1)
                            .queryParam("resultType", "json")
                            .encode()
                            .build()
                            .toUri();

            Map<String, Object> response = restTemplate.getForObject(uri, Map.class);

            if (response == null || !response.containsKey("getInfoOfficeKr")) {
                return;
            }

            Map<String, Object> infoOfficeKr =
                    (Map<String, Object>) response.get("getInfoOfficeKr");
            List<Map<String, Object>> items = (List<Map<String, Object>>) infoOfficeKr.get("item");

            if (items == null || items.isEmpty()) {
                return;
            }

            for (Map<String, Object> item : items) {
                String uioSeq = String.valueOf(item.get("UIO_SEQ"));

                if (item.get("NM") == null || "null".equals(String.valueOf(item.get("NM")))) {
                    continue;
                }

                if (infoOfficeRepository.existsByUioSeq(uioSeq)) continue;

                TourInfoOffice office =
                        TourInfoOffice.builder()
                                .uioSeq(uioSeq)
                                .name(String.valueOf(item.get("NM")))
                                .address(String.valueOf(item.get("ADDR1")))
                                .tel(String.valueOf(item.get("INQRY_TEL")))
                                .opTime(String.valueOf(item.get("OP_TIME")))
                                .lat(String.valueOf(item.get("LAT")))
                                .lng(String.valueOf(item.get("LNG")))
                                .foreignLang(String.valueOf(item.get("FGGG")))
                                .introduction(String.valueOf(item.get("INFOFC_INTRCN")))
                                .build();

                infoOfficeRepository.save(office);
            }
            log.info("부산 관광안내소 데이터 {}건 동기화 완료", items.size());
        } catch (Exception e) {
            log.error("관광안내소 데이터 수집 중 오류 발생", e);
        }
    }
}
