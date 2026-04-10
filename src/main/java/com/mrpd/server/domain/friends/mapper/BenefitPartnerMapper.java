package com.mrpd.server.domain.friends.mapper;

import com.mrpd.server.domain.friends.dto.request.CreateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.friends.dto.response.CreateBenefitPartnerResponse;
import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.friends.entity.FriendsBusinessHour;
import com.mrpd.server.domain.friends.entity.FriendsImage;
import com.mrpd.server.domain.friends.entity.PartnerMenu;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * 베네핏 파트너(BenefitPartner) 엔티티와 베네핏 파트너 관련 DTO 간의 객체 매핑을 처리하는 MapStruct 인터페이스입니다.
 *
 * <p>베네핏 파트너 정보 생성 요청(DTO)을 엔티티로 변환하거나, 엔티티를 응답(DTO)으로 변환하는 역할을 담당합니다.
 */
@Mapper(componentModel = "spring")
public interface BenefitPartnerMapper {

    /**
     * BenefitPartner 엔티티를 CreateBenefitPartnerResponse DTO로 변환합니다.
     *
     * <p>데이터베이스에서 조회된 베네핏 파트너 엔티티 정보를 클라이언트 응답용 DTO로 매핑합니다.
     *
     * @param benefitPartner 변환할 베네핏 파트너 엔티티 객체
     * @return 변환된 {@link CreateBenefitPartnerResponse} DTO 객체
     */
    @Mapping(target = "businessHours", ignore = true)
    CreateBenefitPartnerResponse toCreateBenefitPartnerDto(BenefitPartner benefitPartner);

    /**
     * BenefitPartner 엔티티를 BenefitPartnerDetailResponse DTO로 변환합니다.
     *
     * @param benefitPartner 변환할 베네핏 파트너 엔티티
     * @return 상세 응답 DTO
     */
    @Mapping(source = "user.id", target = "userId")
    @Mapping(target = "rating", ignore = true)
    @Mapping(target = "images", source = "images")
    @Mapping(target = "reviewCount", ignore = true)
    @Mapping(target = "official", source = "official")
    @Mapping(target = "businessHours", source = "businessHourList")
    @Mapping(target = "keywordStats", ignore = true)
    @Mapping(source = "latitude", target = "latitude")
    @Mapping(source = "longitude", target = "longitude")
    BenefitPartnerDetailResponse toDetailDto(BenefitPartner benefitPartner);

    @Mapping(source = "closed", target = "isClosed")
    BenefitPartnerDetailResponse.BusinessHourResponse toBusinessHourResponse(
            FriendsBusinessHour partnerBusinessHour);

    BenefitPartnerDetailResponse.FriendsImageResponse toImageResponseDto(FriendsImage image);

    /**
     * CreateBenefitPartnerRequest DTO를 BenefitPartner 엔티티로 변환합니다.
     *
     * <p>클라이언트의 베네핏 파트너 정보 생성 요청 DTO를 데이터베이스 저장용 엔티티로 매핑합니다. user 필드는 BenefitPartnerService에서 별도로
     * 설정해야 하므로 매핑에서 제외합니다.
     *
     * @param request 베네핏 파트너 정보 생성 요청 정보를 담은 {@link CreateBenefitPartnerRequest} DTO
     * @return {@link BenefitPartner} 엔티티 객체 (user 필드는 제외)
     */
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "rejectionReason", ignore = true)
    @Mapping(target = "businessNumber", ignore = true)
    @Mapping(target = "licenseImages", ignore = true)
    @Mapping(target = "minPrice", ignore = true)
    @Mapping(target = "official", ignore = true)
    @Mapping(target = "businessHourList", ignore = true)
    @Mapping(target = "externalId", ignore = true)
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "officialBusinessHours", ignore = true)
    @Mapping(target = "searchName", ignore = true)
    BenefitPartner toEntity(CreateBenefitPartnerRequest request);

    /**
     * UpdateBenefitPartnerRequest DTO의 정보를 기존 BenefitPartner 엔티티에 업데이트합니다.
     *
     * @param request 수정 요청 정보를 담은 {@link UpdateBenefitPartnerRequest} DTO
     * @param benefitPartner 업데이트할 베네핏 파트너 엔티티
     */
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "menus", ignore = true)
    @Mapping(target = "photo", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "rejectionReason", ignore = true)
    @Mapping(target = "businessNumber", ignore = true)
    @Mapping(target = "licenseImages", ignore = true)
    @Mapping(target = "minPrice", ignore = true)
    @Mapping(target = "businessHourList", ignore = true)
    @Mapping(target = "official", ignore = true)
    @Mapping(target = "externalId", ignore = true)
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "officialBusinessHours", ignore = true)
    @Mapping(target = "searchName", ignore = true)
    void updateEntity(
            UpdateBenefitPartnerRequest request, @MappingTarget BenefitPartner benefitPartner);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "benefitPartner", ignore = true)
    @Mapping(target = "isHalal", source = "halal")
    @Mapping(target = "isVegan", source = "vegan")
    @Mapping(target = "isMain", source = "main")
    @Mapping(target = "searchMenuName", ignore = true)
    PartnerMenu toMenuEntity(CreateBenefitPartnerRequest.MenuRequest menuRequest);

    @Mapping(target = "isHalal", source = "halal")
    @Mapping(target = "isVegan", source = "vegan")
    @Mapping(target = "photo", source = "menuPhoto")
    @Mapping(target = "isMain", source = "main")
    BenefitPartnerDetailResponse.MenuResponse toMenuResponseDto(PartnerMenu partnerMenu);
}
