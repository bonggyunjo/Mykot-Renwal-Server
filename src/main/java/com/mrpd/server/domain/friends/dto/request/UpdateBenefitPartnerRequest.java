package com.mrpd.server.domain.friends.dto.request;

import com.mrpd.server.domain.friends.entity.PartnerCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 혜택 파트너 정보 수정을 위한 요청 DTO
 * 기존 혜택 파트너 정보 수정 시 필요한 정보를 담습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "혜택 파트너 정보 수정 요청")
@Getter
public class UpdateBenefitPartnerRequest {
    private String businessName;
    private String storeTagline;
    private PartnerCategory category;

    // 주소 필드
    private String city;
    private String district;
    private String roadAddress;
    private String detailAddress;

    private String contactNumber;
    private String businessHours;
    private String breakTime;
    private String offDays;

    // 교통 정보
    private String subwayInfo;
    private String busInfo;
    private String parkingInfo;

    private String benefit;
    private String hours;
    private String photo;
}

