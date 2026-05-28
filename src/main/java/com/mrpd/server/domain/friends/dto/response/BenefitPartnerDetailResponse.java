package com.mrpd.server.domain.friends.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.friends.entity.PartnerCategory;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.*;

/**
 * 혜택 파트너 상세 정보를 반환하는 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */

@Schema(description = "혜택 파트너 상세 정보 응답")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BenefitPartnerDetailResponse {
    private Long id;
    @Translate
    private String businessName;
    private String businessNumber;
    private List<LicenseImageResponse> licenseImages;

    @Getter
    @Setter
    public static class LicenseImageResponse {
        private Long id;
        private String imagePath;
    }

    @Translate
    private String storeTagline;
    @Translate
    private String storeIntroduction;
    private PartnerCategory category; // Enum 응답

    private List<BusinessHourResponse> businessHours;

    @Data
    @Builder
    public static class BusinessHourResponse {
        private String dayOfWeek;
        private String openTime;
        private String closeTime;
        private boolean isClosed;
    }

    @Translate
    private String offDays;
    private String breakTime;
    private String contactNumber;

    private String zipCode;
    @Translate
    private String roadAddress;
    @Translate
    private String detailAddress;

    @Translate
    private String subwayInfo;
    @Translate
    private String busInfo;
    @Translate
    private String parkingInfo;
    @Translate
    private String benefit;
    private String photo;
    private List<FriendsImageResponse> images;

    @Getter
    @Setter
    public static class FriendsImageResponse {
        private Long id;
        private String imagePath;
    }

    private Status status;
    private Double rating;
    private long reviewCount;

    @Schema(description = "등록자 ID")
    private Long userId;

    private Integer minPrice;

    @Translate private List<MenuResponse> menus;

    @Data
    @Builder
    public static class MenuResponse {
        private Long id;
        @Translate private String menuName;
        private Long price;
        @Translate private String menuDescription;
        private String photo;
        private boolean isHalal;
        private boolean isVegan;
        private int spicyLevel;
        private boolean isMain;
        private boolean mainService;
    }

    private LocalDateTime createdAt;
    @Translate
    private String rejectionReason;

    @Schema(description = "공식 데이터 여부")
    @JsonProperty("is_official")
    private boolean official;

    private String officialBusinessHours;

    @Translate
    private List<KeywordStatResponse> keywordStats;

    @Data
    @AllArgsConstructor
    public static class KeywordStatResponse {
        private String id;
        private int count;
    }

    private boolean isPromoted;

    private Double latitude;
    private Double longitude;

    @Getter
    @AllArgsConstructor
    public static class SitemapDto {
        private Long id;
        private LocalDateTime modifiedAt;
    }

    private String roadAddressKr;
}
