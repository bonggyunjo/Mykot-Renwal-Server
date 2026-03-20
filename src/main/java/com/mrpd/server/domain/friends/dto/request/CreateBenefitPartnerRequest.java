package com.mrpd.server.domain.friends.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.friends.entity.PartnerCategory;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * 혜택 파트너 정보 생성을 위한 요청 DTO 새로운 혜택 파트너 등록 시 필요한 모든 정보를 담습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Translate
@Schema(description = "혜택 파트너 정보 생성 요청")
@Getter
public class CreateBenefitPartnerRequest {

    @NotBlank(message = "상호명은 필수입니다.")
    private String businessName;

    @NotBlank(message = "사업자번호는 필수입니다.")
    private String businessNumber;

    @Schema(description = "인증 서류 이미지 경로 리스트")
    private List<String> licenseImages;

    private String storeTagline;
    private String storeIntroduction;

    @NotNull(message = "업체 카테고리는 필수입니다.")
    private PartnerCategory category;

    @NotNull(message = "영업시간 정보는 필수입니다.")
    @Size(min = 1, message = "최소 하나 이상의 영업시간 설정이 필요합니다.")
    @Valid
    private List<BusinessHourRequest> businessHours;

    @Getter
    @Setter
    public static class BusinessHourRequest {
        @NotBlank(message = "요일 정보는 필수입니다.")
        private String dayOfWeek;

        private String openTime;
        private String closeTime;

        @JsonProperty("isClosed")
        private boolean isClosed;
    }

    private String offDays;
    private String breakTime;

    @NotBlank(message = "연락처는 필수입니다.")
    private String contactNumber;

    @NotBlank(message = "우편번호는 필수입니다.")
    private String zipCode;

    @NotBlank(message = "기본 주소는 필수입니다.")
    private String roadAddress;

    private String detailAddress;

    private String subwayInfo;
    private String busInfo;
    private String parkingInfo;
    private String benefit;
    private String hours;
    private String photo;

    private List<MenuRequest> menus;

    private Double latitude;
    private Double longitude;

    @Getter
    public static class MenuRequest {
        private String menuName;
        private Long price;
        private String menuDescription;
        private String menuPhoto;

        @JsonProperty("isHalal")
        private boolean isHalal;

        @JsonProperty("isVegan")
        private boolean isVegan;

        private int spicyLevel;

        @JsonProperty("hasNewPhoto")
        private boolean hasNewPhoto;

        @JsonProperty("isMain")
        private boolean isMain;

        @JsonProperty("mainService")
        private boolean mainService = false;
    }
}
