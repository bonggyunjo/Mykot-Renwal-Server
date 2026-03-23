package com.mrpd.server.domain.friends.service;

import com.mrpd.server.domain.friends.entity.*;
import com.mrpd.server.domain.friends.repository.BenefitPartnerRepository;
import com.mrpd.server.domain.translation.service.TranslationService;
import com.mrpd.server.global.Status;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiDataService {

    private final BenefitPartnerRepository repository;
    private final RestTemplate restTemplate;
    private final TranslationService translationService;

    @Value("${api.service-key}")
    private String serviceKey;

    @Value("${admin.api.key}")
    private String adminSecretKey;

    public void validateAdminKey(String userInputKey) {
        if (adminSecretKey == null || !adminSecretKey.equals(userInputKey)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "인증 키가 올바르지 않습니다.");
        }
    }

    private final String FOOD_BASE_URL = "http://apis.data.go.kr/6260000/FoodService/getFoodKr";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanFoodData() {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(FOOD_BASE_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("numOfRows", 100)
                            .queryParam("pageNo", 1)
                            .queryParam("resultType", "json")
                            .build(true)
                            .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);

            List<Map<String, Object>> items = null;
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> getFoodKr =
                        (Map<String, Object>) response.getBody().get("getFoodKr");
                items = (List<Map<String, Object>>) getFoodKr.get("item");

                for (Map<String, Object> item : items) {
                    String externalId = String.valueOf(item.get("UC_SEQ"));
                    if (repository.existsByExternalId(externalId)) continue;

                    Double lat = null;
                    Double lng = null;

                    if (item.get("LAT") != null) {
                        lat = Double.parseDouble(String.valueOf(item.get("LAT")));
                    }
                    if (item.get("LNG") != null) {
                        lng = Double.parseDouble(String.valueOf(item.get("LNG")));
                    }

                    Object rawObj = item.get("MAIN_IMG_NORMAL");
                    String rawPath = (rawObj != null) ? String.valueOf(rawObj) : "";
                    String fullPath = "";
                    if (rawPath != null
                            && !rawPath.isEmpty()
                            && !"null".equalsIgnoreCase(rawPath)) {
                        fullPath =
                                rawPath.startsWith("/")
                                        ? "https://www.visitbusan.net" + rawPath
                                        : rawPath;
                    }

                    if (fullPath.isEmpty()) {
                        continue;
                    }
                    if (fullPath.startsWith("http://")) {
                        fullPath = fullPath.replace("http://", "https://");
                    }

                    Object usageObj = item.get("USAGE_DAY_WEEK_AND_TIME");
                    String usageTimeRaw = (usageObj != null) ? String.valueOf(usageObj).trim() : "";

                    BenefitPartner partner =
                            BenefitPartner.builder()
                                    .businessName(String.valueOf(item.get("MAIN_TITLE")))
                                    .roadAddress(String.valueOf(item.get("ADDR1")))
                                    .businessNumber("OFFICIAL-" + externalId)
                                    .contactNumber(String.valueOf(item.get("CNTCT_TEL")))
                                    .zipCode("00000")
                                    .photo(fullPath)
                                    .externalId(externalId)
                                    .official(true)
                                    .status(Status.APPROVED)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .category(PartnerCategory.FOOD)
                                    .officialBusinessHours(usageTimeRaw)
                                    .latitude(lat)
                                    .longitude(lng)
                                    .build();
                    partner.updateSearchName();
                    Object contentObj = item.get("ITEMCNTNTS");
                    if (contentObj != null) {
                        String introduction = String.valueOf(contentObj);

                        if (!introduction.trim().isEmpty() && !"null".equals(introduction)) {
                            partner.setStoreIntroduction(introduction);
                        }
                    }

                    String detailImgPath = String.valueOf(item.get("MAIN_IMG_NORMAL"));
                    if (detailImgPath != null && !detailImgPath.isEmpty()) {
                        FriendsImage detailImg =
                                FriendsImage.builder()
                                        .imagePath(fullPath)
                                        .benefitPartner(partner)
                                        .build();
                        partner.addImage(detailImg);
                    }

                    String rawMenuName = String.valueOf(item.get("RPRSNTV_MENU"));

                    if (rawMenuName != null
                            && !rawMenuName.isEmpty()
                            && !"null".equals(rawMenuName)) {
                        String cleanedMenuName = rawMenuName.replaceAll("₩[\\d, ]+", "").trim();

                        PartnerMenu menu =
                                PartnerMenu.builder()
                                        .menuName(cleanedMenuName)
                                        .price(0L)
                                        .isMain(true)
                                        .benefitPartner(partner)
                                        .build();
                        menu.updateSearchName();
                        partner.getMenus().add(menu);
                    }

                    repository.save(partner);
                }
            }
        } catch (Exception e) {
            log.error("API 데이터 수집 중 오류 발생", e);
        }
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanFoodTourApi() {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(KOR_SERVICE_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("numOfRows", 100)
                            .queryParam("pageNo", 1)
                            .queryParam("MobileOS", "ETC")
                            .queryParam("MobileApp", "MyKotApp")
                            .queryParam("lDongRegnCd", "26")
                            .queryParam("contentTypeId", "39")
                            .queryParam("_type", "json")
                            .build(true)
                            .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
                Map<String, Object> resWrapper = (Map<String, Object>) responseBody.get("response");
                if (resWrapper == null || resWrapper.get("body") == null) return;

                Map<String, Object> body = (Map<String, Object>) resWrapper.get("body");
                Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");
                if (itemsMap == null || itemsMap.get("item") == null) return;

                List<Map<String, Object>> items = (List<Map<String, Object>>) itemsMap.get("item");

                for (Map<String, Object> item : items) {
                    String externalId = String.valueOf(item.get("contentid"));
                    if (repository.existsByExternalId(externalId)) continue;

                    Double lat = null;
                    Double lng = null;

                    if (item.get("mapy") != null && item.get("mapx") != null) {
                        String strLat = String.valueOf(item.get("mapy"));
                        String strLng = String.valueOf(item.get("mapx"));
                        if (!strLat.isBlank() && !strLng.isBlank()) {
                            lat = Double.parseDouble(strLat);
                            lng = Double.parseDouble(strLng);
                        }
                    }

                    Object photoObj = item.get("firstimage");
                    String photoUrl =
                            (photoObj != null && !"null".equals(String.valueOf(photoObj)))
                                    ? String.valueOf(photoObj).trim()
                                    : "";

                    if (photoUrl.isEmpty()) continue;

                    Thread.sleep(150);

                    Map<String, Object> intro = fetchDetailIntro(externalId, "39");
                    if (intro.isEmpty()) continue;

                    BenefitPartner partner =
                            BenefitPartner.builder()
                                    .businessName(String.valueOf(item.get("title")))
                                    .roadAddress(String.valueOf(item.get("addr1")))
                                    .businessNumber("OFFICIAL-FOOD-" + externalId)
                                    .contactNumber(
                                            String.valueOf(
                                                    item.get("infocenterfood") != null
                                                            ? item.get("infocenterfood")
                                                            : ""))
                                    .photo(photoUrl.replace("http://", "https://"))
                                    .externalId(externalId)
                                    .official(true)
                                    .zipCode("00000")
                                    .latitude(lat)
                                    .longitude(lng)
                                    .status(Status.APPROVED)
                                    .category(PartnerCategory.FOOD)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .officialBusinessHours(
                                            String.valueOf(
                                                    intro.getOrDefault("opentimefood", "정보 없음")))
                                    .offDays(
                                            String.valueOf(
                                                    intro.getOrDefault("restdatefood", "정보 없음")))
                                    .build();

                    String mainMenu = String.valueOf(intro.getOrDefault("firstmenu", ""));
                    if (!mainMenu.isEmpty() && !"null".equals(mainMenu)) {
                        PartnerMenu menu =
                                PartnerMenu.builder()
                                        .menuName(mainMenu.replaceAll("<[^>]*>", "").trim())
                                        .price(0L)
                                        .isMain(true)
                                        .benefitPartner(partner)
                                        .build();
                        menu.updateSearchName();
                        partner.getMenus().add(menu);
                    }

                    repository.save(partner);
                }
            }
        } catch (Exception e) {
            log.error("부산 식당 데이터 수집 중 오류 발생", e);
        }
    }

    private final String SHOPPING_BASE_URL =
            "http://apis.data.go.kr/6260000/ShoppingService/getShoppingKr";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveShoppingData() {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(SHOPPING_BASE_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("numOfRows", 100)
                            .queryParam("pageNo", 1)
                            .queryParam("resultType", "json")
                            .build(true)
                            .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
                Map<String, Object> getShoppingKr =
                        (Map<String, Object>) responseBody.get("getShoppingKr");
                if (getShoppingKr == null) return;

                Object itemObj = getShoppingKr.get("item");
                List<Map<String, Object>> items = new ArrayList<>();

                if (itemObj instanceof List) {
                    items = (List<Map<String, Object>>) itemObj;
                } else if (itemObj instanceof Map) {
                    items.add((Map<String, Object>) itemObj);
                }

                if (items.isEmpty()) {
                    log.warn("수집할 데이터가 없습니다.");
                    return;
                }

                for (Map<String, Object> item : items) {
                    String storeName = String.valueOf(item.get("MAIN_TITLE"));
                    if (storeName == null || "null".equals(storeName)) continue;

                    Double lat = null;
                    Double lng = null;

                    if (item.get("LAT") != null && item.get("LNG") != null) {
                        String strLat = String.valueOf(item.get("LAT"));
                        String strLng = String.valueOf(item.get("LNG"));
                        if (!strLat.isBlank() && !strLng.isBlank()) {
                            lat = Double.parseDouble(strLat);
                            lng = Double.parseDouble(strLng);
                        }
                    }

                    String externalId = "BS-SHOP-" + Math.abs(storeName.hashCode());
                    if (repository.existsByExternalId(externalId)) continue;

                    String tel = String.valueOf(item.get("CNTCT_TEL"));
                    String businessHours = String.valueOf(item.get("USAGE_DAY_WEEK_AND_TIME"));

                    Object rawUrl = item.get("MAIN_IMG_NORMAL");
                    String fileUrl = (rawUrl != null) ? String.valueOf(rawUrl).trim() : null;
                    if (fileUrl == null || fileUrl.isEmpty() || "null".equalsIgnoreCase(fileUrl)) {
                        continue;
                    }
                    if (fileUrl.startsWith("http://")) {
                        fileUrl = fileUrl.replace("http://", "https://");
                    }

                    BenefitPartner partner =
                            BenefitPartner.builder()
                                    .businessName(storeName)
                                    .roadAddress(String.valueOf(item.get("ADDR1")))
                                    .latitude(lat)
                                    .longitude(lng)
                                    .businessNumber("OFFICIAL-FOOD-" + externalId)
                                    .contactNumber("null".equals(tel) ? "" : tel)
                                    .zipCode("00000")
                                    .photo("null".equals(fileUrl) ? "" : fileUrl)
                                    .externalId(externalId)
                                    .official(true)
                                    .status(Status.APPROVED)
                                    .category(PartnerCategory.SHOPPING)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .officialBusinessHours(
                                            "null".equals(businessHours) ? "정보 없음" : businessHours)
                                    .storeIntroduction(String.valueOf(item.get("ITEMCNTNTS")))
                                    .build();
                    partner.updateSearchName();
                    if (partner.getPhoto() != null && !partner.getPhoto().isEmpty()) {
                        FriendsImage detailImg =
                                FriendsImage.builder()
                                        .imagePath(partner.getPhoto())
                                        .benefitPartner(partner)
                                        .build();
                        partner.addImage(detailImg);
                    }

                    repository.save(partner);
                }
            }
        } catch (Exception e) {
            log.error("데이터 수집 중 오류 발생", e);
        }
    }

    private final String KOR_SERVICE_URL =
            "http://apis.data.go.kr/B551011/KorService2/areaBasedList2";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanShoppingTourApi() {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(KOR_SERVICE_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("numOfRows", 100)
                            .queryParam("pageNo", 1)
                            .queryParam("MobileOS", "ETC")
                            .queryParam("MobileApp", "MyKotApp")
                            .queryParam("lDongRegnCd", "26")
                            .queryParam("contentTypeId", "38")
                            .queryParam("_type", "json")
                            .build(true)
                            .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
                Map<String, Object> resWrapper = (Map<String, Object>) responseBody.get("response");
                if (resWrapper == null || resWrapper.get("body") == null) return;

                Map<String, Object> body = (Map<String, Object>) resWrapper.get("body");
                Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");
                if (itemsMap == null || itemsMap.get("item") == null) return;

                List<Map<String, Object>> items = (List<Map<String, Object>>) itemsMap.get("item");

                for (Map<String, Object> item : items) {
                    String externalId = String.valueOf(item.get("contentid"));
                    if (repository.existsByExternalId(externalId)) continue;

                    Double lat = null;
                    Double lng = null;

                    if (item.get("mapy") != null && item.get("mapx") != null) {
                        String strLat = String.valueOf(item.get("mapy"));
                        String strLng = String.valueOf(item.get("mapx"));
                        if (!strLat.isBlank() && !strLng.isBlank()) {
                            lat = Double.parseDouble(strLat);
                            lng = Double.parseDouble(strLng);
                        }
                    }

                    Map<String, Object> intro = fetchDetailIntro(externalId, "38");

                    Object photoObj = item.get("firstimage");
                    String photoUrl =
                            (photoObj != null && !"null".equals(String.valueOf(photoObj)))
                                    ? String.valueOf(photoObj).trim()
                                    : "";

                    if (photoUrl.isEmpty()) continue;

                    if (photoUrl.startsWith("http://")) {
                        photoUrl = photoUrl.replace("http://", "https://");
                    }

                    BenefitPartner partner =
                            BenefitPartner.builder()
                                    .businessName(String.valueOf(item.get("title")))
                                    .roadAddress(String.valueOf(item.get("addr1")))
                                    .businessNumber("OFFICIAL-SHOP-" + externalId)
                                    .contactNumber(
                                            String.valueOf(
                                                    item.get("tel") != null ? item.get("tel") : ""))
                                    .zipCode(
                                            String.valueOf(
                                                    item.get("zipcode") != null
                                                            ? item.get("zipcode")
                                                            : "00000"))
                                    .photo(photoUrl)
                                    .externalId(externalId)
                                    .official(true)
                                    .status(Status.APPROVED)
                                    .category(PartnerCategory.SHOPPING)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .officialBusinessHours(String.valueOf(intro.get("opentime")))
                                    .offDays(String.valueOf(intro.get("restdateshopping")))
                                    .latitude(lat)
                                    .longitude(lng)
                                    .build();

                    partner.updateSearchName();

                    if (partner.getPhoto() != null && !partner.getPhoto().isEmpty()) {
                        FriendsImage detailImg =
                                FriendsImage.builder()
                                        .imagePath(partner.getPhoto())
                                        .benefitPartner(partner)
                                        .build();
                        partner.addImage(detailImg);
                    }
                    Object saleItemObj = intro.get("saleitem");
                    String saleItemName =
                            (saleItemObj != null && !"null".equals(String.valueOf(saleItemObj)))
                                    ? String.valueOf(saleItemObj).trim()
                                    : "";

                    Object costObj = intro.get("saleitemcost");
                    String saleItemCost =
                            (costObj != null && !"null".equals(String.valueOf(costObj)))
                                    ? String.valueOf(costObj).trim()
                                    : "";

                    if (!saleItemName.isEmpty()) {
                        long price = 0L;
                        try {
                            String numericCost = saleItemCost.replaceAll("[^0-9]", "");
                            if (!numericCost.isEmpty()) {
                                price = Long.parseLong(numericCost);
                            }
                        } catch (NumberFormatException e) {
                            log.warn("가격 파싱 실패: {}", saleItemCost);
                        }

                        PartnerMenu menu =
                                PartnerMenu.builder()
                                        .menuName(saleItemName)
                                        .price(price)
                                        .isMain(true)
                                        .benefitPartner(partner)
                                        .build();

                        menu.updateSearchName();
                        partner.getMenus().add(menu);
                    }

                    repository.save(partner);
                }
                log.info("관광공사 API 부산 쇼핑 데이터 {}건 동기화 완료", items.size());
            }
        } catch (Exception e) {
            log.error("부산 쇼핑 관광 API 수집 중 오류 발생", e);
        }
    }

    private final String WELLNESS_BASE_URL =
            "http://apis.data.go.kr/B551011/WellnessTursmService/areaBasedList";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanBeautyData() {
        fetchBeautyData();
    }

    private void fetchBeautyData() {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(WELLNESS_BASE_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("numOfRows", 100)
                            .queryParam("pageNo", 1)
                            .queryParam("MobileOS", "ETC")
                            .queryParam("MobileApp", "MyKotApp")
                            .queryParam("lDongRegnCd", "26")
                            .queryParam("contentTypeId", "12")
                            .queryParam("langDivCd", "KOR")
                            .queryParam("_type", "json")
                            .build(true)
                            .toUri();

            processAndSave(
                    uri,
                    PartnerCategory.BEAUTY,
                    "OFFICIAL-BEAUTY-",
                    "orgImage",
                    "contentId",
                    "baseAddr");
        } catch (Exception e) {
            log.error("부산 뷰티 API 데이터 수집 중 오류 발생", e);
        }
    }

    private void processAndSave(
            URI uri,
            PartnerCategory category,
            String idPrefix,
            String imageKey,
            String idKey,
            String addrKey) {
        ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
        Map<String, Object> responseBody = response.getBody();

        if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
            Map<String, Object> resWrapper = (Map<String, Object>) responseBody.get("response");
            if (resWrapper == null || resWrapper.get("body") == null) return;

            Map<String, Object> body = (Map<String, Object>) resWrapper.get("body");
            Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");
            if (itemsMap == null || itemsMap.get("item") == null) return;

            List<Map<String, Object>> items = (List<Map<String, Object>>) itemsMap.get("item");

            for (Map<String, Object> item : items) {
                String externalId = String.valueOf(item.get(idKey));
                if (repository.existsByExternalId(externalId)) continue;

                Double lat = null;
                Double lng = null;

                if (item.get("mapy") != null && item.get("mapx") != null) {
                    String strLat = String.valueOf(item.get("mapy"));
                    String strLng = String.valueOf(item.get("mapx"));
                    if (!strLat.isBlank() && !strLng.isBlank()) {
                        lat = Double.parseDouble(strLat);
                        lng = Double.parseDouble(strLng);
                    }
                }

                Object photoObj = item.get(imageKey);
                String photoUrl =
                        (photoObj != null && !"null".equals(String.valueOf(photoObj)))
                                ? String.valueOf(photoObj).trim()
                                : "";

                if (photoUrl.isEmpty()) continue;

                Map<String, Object> commonInfo = fetchWellnessCommon(externalId);
                String overview = String.valueOf(commonInfo.getOrDefault("overview", ""));
                String cleanOverview =
                        overview.replaceAll("<[^>]*>", "").replaceAll("\\s+", " ").trim();

                if (photoUrl.startsWith("http://")) {
                    photoUrl = photoUrl.replace("http://", "https://");
                }

                Object telObj = item.get("tel");
                String tel =
                        (telObj != null && !"null".equals(String.valueOf(telObj)))
                                ? String.valueOf(telObj)
                                : "";

                BenefitPartner partner =
                        BenefitPartner.builder()
                                .businessName(String.valueOf(item.get("title")))
                                .roadAddress(String.valueOf(item.get(addrKey)))
                                .businessNumber(idPrefix + externalId)
                                .contactNumber(tel)
                                .zipCode(
                                        item.get("zipCd") != null
                                                ? String.valueOf(item.get("zipCd"))
                                                : "")
                                .photo(photoUrl)
                                .externalId(externalId)
                                .official(true)
                                .status(Status.APPROVED)
                                .category(category)
                                .source(BenefitPartner.DataSource.TOUR_API)
                                .storeIntroduction(cleanOverview)
                                .latitude(lat)
                                .longitude(lng)
                                .build();
                partner.updateSearchName();

                if (!partner.getPhoto().isEmpty()) {
                    FriendsImage detailImg =
                            FriendsImage.builder()
                                    .imagePath(partner.getPhoto())
                                    .benefitPartner(partner)
                                    .build();
                    partner.addImage(detailImg);
                }

                repository.save(partner);
            }
        }
    }

    private final String WELLNESS_COMMON_URL =
            "http://apis.data.go.kr/B551011/WellnessTursmService/detailCommon";

    /** 웰니스 관광정보 공통정보 조회 (개요, 홈페이지 등 보충) */
    private Map<String, Object> fetchWellnessCommon(String contentId) {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(WELLNESS_COMMON_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("MobileOS", "ETC")
                            .queryParam("MobileApp", "MyKotApp")
                            .queryParam("numOfRows", 100)
                            .queryParam("pageNo", 1)
                            .queryParam("contentId", contentId)
                            .queryParam("_type", "json")
                            .queryParam("langDivCd", "KOR")
                            .build(true)
                            .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> resWrapper =
                        (Map<String, Object>) response.getBody().get("response");
                Map<String, Object> body = (Map<String, Object>) resWrapper.get("body");
                Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");

                if (itemsMap != null && itemsMap.get("item") != null) {
                    Object itemObj = itemsMap.get("item");
                    if (itemObj instanceof List) {
                        return ((List<Map<String, Object>>) itemObj).get(0);
                    } else {
                        return (Map<String, Object>) itemObj;
                    }
                }
            }
        } catch (Exception e) {
            log.error("웰니스 공통정보 수집 실패 contentId: {}", contentId);
        }
        return Map.of();
    }

    private final String STAY_BASE_URL = "http://apis.data.go.kr/B551011/KorService2/searchStay2";
    private final String INTRO_URL = "http://apis.data.go.kr/B551011/KorService2/detailIntro2";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanStayData() {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(STAY_BASE_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("numOfRows", 100)
                            .queryParam("pageNo", 1)
                            .queryParam("MobileOS", "ETC")
                            .queryParam("MobileApp", "MyKotApp")
                            .queryParam("lDongRegnCd", "26")
                            .queryParam("arrange", "R")
                            .queryParam("_type", "json")
                            .build(true)
                            .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
                Map<String, Object> resWrapper = (Map<String, Object>) responseBody.get("response");
                if (resWrapper == null || resWrapper.get("body") == null) return;

                Map<String, Object> body = (Map<String, Object>) resWrapper.get("body");
                Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");
                if (itemsMap == null || itemsMap.get("item") == null) return;

                List<Map<String, Object>> items = (List<Map<String, Object>>) itemsMap.get("item");

                for (Map<String, Object> item : items) {
                    Object photoObj = item.get("firstimage");
                    String photoUrl =
                            (photoObj != null && !"null".equals(String.valueOf(photoObj)))
                                    ? String.valueOf(photoObj).trim()
                                    : "";

                    if (photoUrl.isEmpty()) continue;

                    String contentId = String.valueOf(item.get("contentid"));
                    if (repository.existsByExternalId(contentId)) continue;

                    Double lat = null;
                    Double lng = null;

                    if (item.get("mapy") != null && item.get("mapx") != null) {
                        String strLat = String.valueOf(item.get("mapy"));
                        String strLng = String.valueOf(item.get("mapx"));
                        if (!strLat.isBlank() && !strLng.isBlank()) {
                            lat = Double.parseDouble(strLat);
                            lng = Double.parseDouble(strLng);
                        }
                    }

                    Map<String, Object> introInfo = fetchDetailIntro(contentId, "32");

                    if (photoUrl.startsWith("http://")) {
                        photoUrl = photoUrl.replace("http://", "https://");
                    }

                    String detailIntroduction =
                            String.format(
                                    "객실수: %s / 취사여부: %s / 주차: %s / 부대시설: %s",
                                    introInfo.getOrDefault("roomcount", "-"),
                                    introInfo.getOrDefault("chkcooking", "-"),
                                    introInfo.getOrDefault("parkinglodging", "-"),
                                    introInfo.getOrDefault("subfacility", "-"));

                    BenefitPartner partner =
                            BenefitPartner.builder()
                                    .businessName(String.valueOf(item.get("title")))
                                    .roadAddress(String.valueOf(item.get("addr1")))
                                    .businessNumber("OFFICIAL-STAY-" + contentId)
                                    .contactNumber(
                                            String.valueOf(
                                                    item.get("tel") != null ? item.get("tel") : ""))
                                    .zipCode(
                                            String.valueOf(
                                                    item.get("zipcode") != null
                                                            ? item.get("zipcode")
                                                            : "00000"))
                                    .photo(photoUrl)
                                    .externalId(contentId)
                                    .official(true)
                                    .status(Status.APPROVED)
                                    .category(PartnerCategory.STAY)
                                    .storeIntroduction(detailIntroduction)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .latitude(lat)
                                    .longitude(lng)
                                    .officialBusinessHours(
                                            String.format(
                                                    "입실: %s / 퇴실: %s",
                                                    introInfo.getOrDefault("checkintime", "정보없음"),
                                                    introInfo.getOrDefault("checkouttime", "정보없음")))
                                    .build();

                    partner.updateSearchName();

                    FriendsImage detailImg =
                            FriendsImage.builder()
                                    .imagePath(photoUrl)
                                    .benefitPartner(partner)
                                    .build();
                    partner.addImage(detailImg);

                    repository.save(partner);
                }
                log.info("부산 숙박 데이터 동기화 완료");
            }
        } catch (Exception e) {
            log.error("부산 숙박 API 데이터 수집 중 오류 발생", e);
        }
    }

    /**
     * 관광공사 상세 소개 정보 공통 조회 메서드
     *
     * @param contentId 콘텐츠 ID
     * @param contentTypeId 콘텐츠 타입 ID (숙박:32, 쇼핑:38, 음식점:39 등)
     * @return 상세 정보 Map
     */
    private Map<String, Object> fetchDetailIntro(String contentId, String contentTypeId) {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(INTRO_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("MobileOS", "ETC")
                            .queryParam("MobileApp", "MyKotApp")
                            .queryParam("contentId", contentId)
                            .queryParam("contentTypeId", contentTypeId)
                            .queryParam("_type", "json")
                            .build(true)
                            .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseMap =
                        (Map<String, Object>) response.getBody().get("response");
                if (responseMap == null || responseMap.get("body") == null) return Map.of();

                Map<String, Object> body = (Map<String, Object>) responseMap.get("body");
                Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");

                if (itemsMap == null || itemsMap.get("item") == null) return Map.of();

                Object itemObj = itemsMap.get("item");
                if (itemObj instanceof List) {
                    List<Map<String, Object>> items = (List<Map<String, Object>>) itemObj;
                    return !items.isEmpty() ? items.get(0) : Map.of();
                } else if (itemObj instanceof Map) {
                    return (Map<String, Object>) itemObj;
                }
            }
        } catch (Exception e) {
            log.error("상세 정보 수집 실패 - contentId: {}, type: {}", contentId, contentTypeId, e);
        }
        return Map.of();
    }

    @Transactional
    public void fetchAndSaveBusanWellnessData() {
        try {
            String url = "https://english.visitkorea.or.kr/svc/pge/pgeDataSetContsList.do";
            URI uri =
                    UriComponentsBuilder.fromUriString(url)
                            .queryParam("dataSetId", "116")
                            .queryParam("menuSn", "923")
                            .queryParam("page", "1")
                            .queryParam("pageSize", "100")
                            .build()
                            .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
                Map<String, Object> dataMap = (Map<String, Object>) responseBody.get("data");
                List<Map<String, Object>> contents =
                        (List<Map<String, Object>>) dataMap.get("contents");

                for (Map<String, Object> item : contents) {
                    if (!"Busan".equals(item.get("rprsRgnNm"))) continue;

                    String externalId =
                            "WELLNESS-" + Math.abs(String.valueOf(item.get("contsTtl")).hashCode());
                    if (repository.existsByExternalId(externalId)) continue;

                    Double lat = null;
                    Double lng = null;

                    if (item.get("lat") != null && item.get("lot") != null) {
                        String strLat = String.valueOf(item.get("lat"));
                        String strLng = String.valueOf(item.get("lot"));
                        if (!strLat.isBlank() && !strLng.isBlank()) {
                            lat = Double.parseDouble(strLat);
                            lng = Double.parseDouble(strLng);
                        }
                    }

                    String rawTitle = String.valueOf(item.get("contsTtl"));
                    String cleanTitle = extractKoreanTitle(rawTitle);

                    String rawAddr = String.valueOf(item.get("contsAddr"));
                    String rawDesc = String.valueOf(item.get("contsExpln"));
                    String translatedAddr = translationService.translate(rawAddr, "ko");
                    String translatedDesc = translationService.translate(rawDesc, "ko");

                    String rawPhone =
                            String.valueOf(item.get("telno") != null ? item.get("telno") : "");
                    String cleanPhone = rawPhone.replace("+82-", "0").trim();

                    BenefitPartner partner =
                            BenefitPartner.builder()
                                    .businessName(cleanTitle)
                                    .zipCode("00000")
                                    .roadAddress(translatedAddr)
                                    .contactNumber(cleanPhone)
                                    .photo(String.valueOf(item.get("rprsImgUrl")))
                                    .storeIntroduction(translatedDesc)
                                    .externalId(externalId)
                                    .businessNumber("OFFICIAL-WELLNESS-" + externalId)
                                    .official(true)
                                    .latitude(lat)
                                    .longitude(lng)
                                    .status(Status.APPROVED)
                                    .category(PartnerCategory.BEAUTY)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .build();

                    partner.updateSearchName();
                    repository.save(partner);
                }
            }
        } catch (Exception e) {
            log.error("부산 웰니스 데이터 자바 통합 수집 중 오류 발생", e);
        }
    }

    private String extractKoreanTitle(String rawTitle) {
        Pattern pattern = Pattern.compile("\\((.*?)\\)");
        Matcher matcher = pattern.matcher(rawTitle);
        return matcher.find() ? matcher.group(1) : rawTitle;
    }
}
