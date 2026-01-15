package com.mrpd.server.domain.friends.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.friends.entity.PartnerCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Schema(description = "혜택 파트너 정보 수정 요청")
@Getter
@Setter
public class UpdateBenefitPartnerRequest {
    private String businessName;
    private String storeTagline;
    private PartnerCategory category;

    private String city;
    private String district;
    private String roadAddress;
    private String detailAddress;

    private String contactNumber;
    private String businessHours;
    private String breakTime;
    private String offDays;

    private String subwayInfo;
    private String busInfo;
    private String parkingInfo;

    private String benefit;

    private List<MenuRequest> menus;

    private String photo;
    private List<Long> deletedPhotoIds;

    @Getter
    @Setter
    public static class MenuRequest {
        @Schema(description = "메뉴 ID (기존 메뉴 수정 시 필수, 새 메뉴 추가 시 null)")
        private Long menuId;

        private String menuName;
        private Long price;
        private String menuDescription;
        @JsonProperty("isHalal")
        private boolean isHalal;
        @JsonProperty("isVegan")
        private boolean isVegan;
        private int spicyLevel;
        @JsonProperty("isPhotoDeleted")
        private boolean isPhotoDeleted;
        private boolean hasNewPhoto;
        @JsonProperty("isMain")
        private boolean isMain;
    }
}