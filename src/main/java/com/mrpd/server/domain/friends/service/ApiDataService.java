package com.mrpd.server.domain.friends.service;

import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.friends.entity.FriendsImage;
import com.mrpd.server.domain.friends.entity.PartnerCategory;
import com.mrpd.server.domain.friends.entity.PartnerMenu;
import com.mrpd.server.domain.friends.repository.BenefitPartnerRepository;
import com.mrpd.server.global.Status;
import java.net.URI;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiDataService {

    private final BenefitPartnerRepository repository;
    private final RestTemplate restTemplate;

    @Value("${api.service-key}")
    private String serviceKey;

    private final String BASE_URL = "http://apis.data.go.kr/6260000/FoodService/getFoodKr";

    @EventListener(ApplicationReadyEvent.class)
    public void initData() {
        if (repository.count() == 0) {
            log.info("DB가 비어있어 데이터를 자동으로 수집합니다.");
            fetchAndSaveBusanFoodData();
            fetchAndSaveHaeundaeShoppingData();
            fetchAndSaveBusanBeautyData();
        } else {
            log.info("이미 데이터가 존재하여 자동 수집을 건너뜁니다.");
        }
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveBusanFoodData() {
        try {
            URI uri =
                    UriComponentsBuilder.fromUriString(BASE_URL)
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

                    BenefitPartner partner =
                            BenefitPartner.builder()
                                    .businessName(String.valueOf(item.get("MAIN_TITLE")))
                                    .roadAddress(String.valueOf(item.get("ADDR1")))
                                    .businessNumber("OFFICIAL-" + externalId)
                                    .contactNumber(String.valueOf(item.get("CNTCT_TEL")))
                                    .zipCode("00000")
                                    .photo(fullPath)
                                    .externalId(externalId)
                                    .isOfficial(true)
                                    .status(Status.APPROVED)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .category(PartnerCategory.FOOD)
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
            "http://apis.data.go.kr/3330000/HeaundaeShopMallInfoService/getShoppingMallList";

    @Transactional
    @SuppressWarnings("unchecked")
    public void fetchAndSaveHaeundaeShoppingData() {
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

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> mainData =
                        (Map<String, Object>) responseBody.get("getShoppingMallList");

                if (mainData == null) {
                    return;
                }

                List<Map<String, Object>> items = (List<Map<String, Object>>) mainData.get("item");

                if (items == null || items.isEmpty()) {
                    log.warn("수집할 데이터가 없습니다.");
                    return;
                }

                for (Map<String, Object> item : items) {
                    String storeName = String.valueOf(item.get("storeName"));
                    String externalId = "SHOP-" + Math.abs(storeName.hashCode());

                    if (repository.existsByExternalId(externalId)) continue;

                    String tel = String.valueOf(item.get("tel"));
                    if (tel == null || "null".equals(tel) || tel.trim().isEmpty()) {
                        tel = "";
                    }

                    Object fileObj = item.get("file_url");
                    String fileUrl =
                            (fileObj != null && !"null".equals(String.valueOf(fileObj)))
                                    ? String.valueOf(fileObj)
                                    : "";

                    if (!fileUrl.isEmpty() && fileUrl.startsWith("http://")) {
                        fileUrl = fileUrl.replace("http://", "https://");
                    }

                    BenefitPartner partner =
                            BenefitPartner.builder()
                                    .businessName(storeName)
                                    .roadAddress(String.valueOf(item.get("address")))
                                    .businessNumber("OFFICIAL-" + externalId)
                                    .contactNumber(tel)
                                    .zipCode("00000")
                                    .photo(fileUrl)
                                    .externalId(externalId)
                                    .isOfficial(true)
                                    .status(Status.APPROVED)
                                    .category(PartnerCategory.SHOPPING)
                                    .source(BenefitPartner.DataSource.TOUR_API)
                                    .build();

                    Object introObj = item.get("introduction");
                    if (introObj != null && !"null".equals(String.valueOf(introObj))) {
                        partner.setStoreIntroduction(String.valueOf(introObj).trim());
                    }

                    if (fileUrl != null && !fileUrl.isEmpty() && !"null".equals(fileUrl)) {
                        FriendsImage detailImg =
                                FriendsImage.builder()
                                        .imagePath(fileUrl)
                                        .benefitPartner(partner)
                                        .build();
                        partner.addImage(detailImg);
                    }

                    repository.save(partner);
                }
            }
        } catch (Exception e) {
            log.error("해운대 쇼핑 API 데이터 수집 중 오류 발생", e);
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

                    if (!photoUrl.isEmpty() && photoUrl.startsWith("http://")) {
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
                                    .isOfficial(true)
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
}
