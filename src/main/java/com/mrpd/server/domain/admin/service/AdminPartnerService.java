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
     * 관리자 전용: 모든 상태의 베네핏 파트너 목록 조회
     * Status에 상관없이 모든 베네핏 파트너를 조회합니다.
     */
    public RsData<List<BenefitPartnerDetailResponse>> getPartnerList() {
        return benefitPartnerService.getAllBenefitPartnersByAdmin();
    }

    /**
     * 관리자 전용: 베네핏 파트너 상세 조회
     * Status에 상관없이 모든 상태의 베네핏 파트너를 조회할 수 있습니다.
     */
    public RsData<BenefitPartnerDetailResponse> getPartnerDetail(Long partnerId) {
        return benefitPartnerService.getBenefitPartnerDetailByAdmin(partnerId);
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
