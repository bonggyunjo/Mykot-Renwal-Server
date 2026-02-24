package com.mrpd.server.domain.friends.service;

import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.friends.entity.FriendsImage;
import com.mrpd.server.domain.friends.entity.PartnerCategory;
import com.mrpd.server.domain.friends.entity.PartnerMenu;
import com.mrpd.server.domain.friends.repository.BenefitPartnerRepository;
import com.mrpd.server.global.Status;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
                            .queryParam("numOfRows", 1000)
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
                                    .build();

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
                        partner.getMenus().add(menu);
                    }

                    repository.save(partner);
                }
            }
        } catch (Exception e) {
            log.error("API 데이터 수집 중 오류 발생", e);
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
                            .queryParam("numOfRows", 1000)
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
                                    .businessNumber("OFFICIAL-" + externalId)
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

    private final String WELLNESS_BASE_URL =
            "http://apis.data.go.kr/B551011/WellnessTursmService/areaBasedList";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanBeautyData() {
        try {

            URI uri =
                    UriComponentsBuilder.fromUriString(WELLNESS_BASE_URL)
                            .queryParam("serviceKey", serviceKey.trim())
                            .queryParam("numOfRows", 1000)
                            .queryParam("pageNo", 1)
                            .queryParam("MobileOS", "ETC")
                            .queryParam("MobileApp", "MyKotApp")
                            .queryParam("lDongRegnCd", "26")
                            .queryParam("wellnessThemaCd", "EX050500")
                            .queryParam("langDivCd", "KOR")
                            .queryParam("_type", "json")
                            .build(true)
                            .toUri();

            log.info("요청 URI: {}", uri);

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
                if (responseBody.containsKey("resultCode")
                        && !"0000".equals(String.valueOf(responseBody.get("resultCode")))) {
                    return;
                }
                Map<String, Object> resWrapper = (Map<String, Object>) responseBody.get("response");
                if (resWrapper == null) {
                    return;
                }

                Map<String, Object> body = (Map<String, Object>) resWrapper.get("body");
                if (body == null) {
                    return;
                }

                Map<String, Object> itemsMap = (Map<String, Object>) body.get("items");
                if (itemsMap == null || itemsMap.get("item") == null) {
                    return;
                }

                List<Map<String, Object>> items = (List<Map<String, Object>>) itemsMap.get("item");

                for (Map<String, Object> item : items) {
                    String externalId = String.valueOf(item.get("contentId"));
                    if (repository.existsByExternalId(externalId)) continue;

                    Object photoObj = item.get("orgImage");
                    String photoUrl =
                            (photoObj != null && !"null".equals(String.valueOf(photoObj)))
                                    ? String.valueOf(photoObj)
                                    : "";

                    if (photoUrl.isEmpty()) {
                        continue;
                    }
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
                                    .roadAddress(String.valueOf(item.get("baseAddr")))
                                    .businessNumber("OFFICIAL-BEAUTY-" + externalId)
                                    .contactNumber(tel)
                                    .zipCode(String.valueOf(item.get("zipCd")))
                                    .photo(photoUrl)
                                    .externalId(externalId)
                                    .official(true)
                                    .status(Status.APPROVED)
                                    .category(PartnerCategory.BEAUTY)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .build();

                    repository.save(partner);
                }
            }
        } catch (Exception e) {
            log.error("부산 뷰티 API 데이터 수집 중 오류 발생", e);
        }
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveAllDistrictStayData() {
        Map<String, String> districtApis = new LinkedHashMap<>();
        districtApis.put(
                "해운대구",
                "https://api.odcloud.kr/api/3072179/v1/uddi:b7069543-4810-4670-bdb6-c03168ae3992");
        districtApis.put(
                "기장군",
                "https://api.odcloud.kr/api/3072179/v1/uddi:0c25c4fa-0553-4af4-8349-bda8214af150");
        districtApis.put(
                "진구",
                "https://api.odcloud.kr/api/15025674/v1/uddi:24bb5c75-4f5e-4cef-b432-ad3efbfabd1a");

        int totalSaved = 0;

        for (Map.Entry<String, String> entry : districtApis.entrySet()) {
            String districtName = entry.getKey();
            String apiUrl = entry.getValue();

            try {
                URI uri =
                        UriComponentsBuilder.fromUriString(apiUrl)
                                .queryParam("serviceKey", serviceKey.trim())
                                .queryParam("page", 1)
                                .queryParam("perPage", 10)
                                .build(true)
                                .toUri();

                ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
                Map<String, Object> responseBody = response.getBody();

                if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
                    List<Map<String, Object>> items =
                            (List<Map<String, Object>>) responseBody.get("data");

                    if (items == null || items.isEmpty()) {
                        log.warn("{} 데이터를 찾을 수 없습니다.", districtName);
                        continue;
                    }

                    for (Map<String, Object> item : items) {
                        String storeName = getFirstValidKey(item, "업소명", "시설명", "상호명");
                        if (storeName == null) continue;

                        String externalId =
                                "STAY-" + districtName + "-" + Math.abs(storeName.hashCode());
                        if (repository.existsByExternalId(externalId)) continue;

                        String addr = getFirstValidKey(item, "소재지도로명주소", "주소", "도로명주소");
                        String tel = getFirstValidKey(item, "연락처", "전화번호");

                        BenefitPartner partner =
                                BenefitPartner.builder()
                                        .businessName(storeName)
                                        .roadAddress(addr != null ? addr : districtName + " 내")
                                        .businessNumber("OFFICIAL-" + externalId)
                                        .contactNumber(tel != null ? tel : "")
                                        .externalId(externalId)
                                        .official(true)
                                        .status(Status.APPROVED)
                                        .category(PartnerCategory.STAY)
                                        .source(BenefitPartner.DataSource.TOUR_API)
                                        .officialBusinessHours("체크인 시간 확인 필요")
                                        .build();

                        repository.save(partner);
                        totalSaved++;
                    }
                    log.info("{} 숙박 데이터 {}건 처리 완료", districtName, items.size());
                }
            } catch (Exception e) {
                log.error("{} API 호출 중 오류 발생", districtName, e);
            }
        }
        log.info("모든 구 숙박 데이터 수집 완료! 총 {}건 저장", totalSaved);
    }

    private String getFirstValidKey(Map<String, Object> item, String... keys) {
        for (String key : keys) {
            Object val = item.get(key);
            if (val != null
                    && !String.valueOf(val).isEmpty()
                    && !"null".equals(String.valueOf(val))) {
                return String.valueOf(val).trim();
            }
        }
        return null;
    }
}
