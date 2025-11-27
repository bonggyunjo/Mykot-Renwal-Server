package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.benefitpartner.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.benefitpartner.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.benefitpartner.service.BenefitPartnerService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminPartnerService {

    private final BenefitPartnerService benefitPartnerService;

    /**
     * 관리자 전용: 베네핏 파트너 목록 조회
     */
    public RsData<List<BenefitPartnerDetailResponse>> getPartnerList() {
        return benefitPartnerService.getAllBenefitPartners();
    }

    /**
     * 관리자 전용: 베네핏 파트너 상세 조회
     */
    public RsData<BenefitPartnerDetailResponse> getPartnerDetail(Long partnerId) {
        return benefitPartnerService.getBenefitPartnerDetail(partnerId);
    }

    /**
     * 관리자 전용: 베네핏 파트너 상태 변경
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<BenefitPartnerDetailResponse> changePartnerStatus(Long partnerId, Status newStatus) {
        return benefitPartnerService.changeStatus(partnerId, newStatus);
    }

    /**
     * 관리자 전용: 베네핏 파트너 정보 수정
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<BenefitPartnerDetailResponse> updatePartner(Long partnerId, UpdateBenefitPartnerRequest request) {
        return benefitPartnerService.updateBenefitPartnerByAdmin(partnerId, request);
    }

    /**
     * 관리자 전용: 베네핏 파트너 정보 삭제
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<?> deletePartner(Long partnerId) {
        return benefitPartnerService.deleteBenefitPartnerByAdmin(partnerId);
    }
}
