package com.mrpd.server.domain.friends.dto.request;

import com.mrpd.server.domain.friends.entity.PartnerCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.List;

/**
 * 혜택 파트너 정보 생성을 위한 요청 DTO
 * 새로운 혜택 파트너 등록 시 필요한 모든 정보를 담습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "혜택 파트너 정보 생성 요청")
@Getter
public class CreateBenefitPartnerRequest {

    @NotBlank(message = "상호명은 필수입니다.")
    private String businessName;

    private String storeTagline; // 매장 어필 문구

    @NotNull(message = "업체 카테고리는 필수입니다.")
    private PartnerCategory category;

    @NotBlank(message = "영업시간은 필수입니다.")
    private String businessHours;
    private String offDays;
    private String breakTime;
    @NotBlank(message = "연락처는 필수입니다.")
    private String contactNumber;

    // 주소 세분화
    @NotBlank(message = "시/도는 필수입니다.")
    private String city;
    @NotBlank(message = "구/군은 필수입니다.")
    private String district;
    @NotBlank(message = "기본 주소는 필수입니다.")
    private String roadAddress;
    private String detailAddress;

    // 교통 및 주차 정보 (Step 3)
    private String subwayInfo;
    private String busInfo;
    private String parkingInfo;

    private String benefit; // 제공 혜택
    private String hours;
    private String photo;

    // 메뉴 리스트 추가 (Step 5)
    private List<MenuRequest> menus;

    @Getter
    public static class MenuRequest {
        private String menuName;
        private Long price;
        private String menuDescription;
        private String menuPhoto;
        private boolean isHalal;
        private boolean isVegan;
        private int spicyLevel;
    }
}

