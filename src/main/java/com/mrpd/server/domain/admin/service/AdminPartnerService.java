package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.friends.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.friends.dto.response.FriendsEditInformationResponse;
import com.mrpd.server.domain.friends.entity.FriendsEditInformation;
import com.mrpd.server.domain.friends.mapper.BenefitPartnerMapper;
import com.mrpd.server.domain.friends.service.BenefitPartnerService;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AdminPartnerService {

    private final BenefitPartnerService benefitPartnerService;
    private final FileStorageService fileStorageService;
    private final BenefitPartnerMapper benefitPartnerMapper;

    /** 관리자 전용: 모든 상태의 베네핏 파트너 목록 조회 Status에 상관없이 모든 베네핏 파트너를 조회합니다. */
    public RsData<List<BenefitPartnerDetailResponse>> getPartnerList(Status status) {
        return benefitPartnerService.getAllBenefitPartnersByAdmin(status);
    }

    /** 관리자 전용: 베네핏 파트너 상세 조회 Status에 상관없이 모든 상태의 베네핏 파트너를 조회할 수 있습니다. */
    public RsData<BenefitPartnerDetailResponse> getPartnerDetail(Long partnerId) {
        return benefitPartnerService.getBenefitPartnerDetailByAdmin(partnerId);
    }

    /** 관리자 전용: 베네핏 파트너 상태 변경 권한 체크는 컨트롤러에서 @PreAuthorize로 처리 */
    public RsData<BenefitPartnerDetailResponse> changePartnerStatus(
            Long partnerId, Status status, String reason, String category) {
        return benefitPartnerService.changeStatus(partnerId, status, reason, category);
    }

    /** 관리자 전용: 베네핏 파트너 정보 수정 권한 체크는 컨트롤러에서 @PreAuthorize로 처리 */
    public RsData<BenefitPartnerDetailResponse> updatePartner(
            Long partnerId,
            UpdateBenefitPartnerRequest request,
            @RequestPart(value = "mainImage", required = false) MultipartFile mainImage,
            @RequestPart(value = "detailImages", required = false) List<MultipartFile> detailImages,
            @RequestPart(value = "menuImages", required = false) List<MultipartFile> menuImages) {
        return benefitPartnerService.updateBenefitPartnerByAdmin(
                partnerId, request, mainImage, detailImages, menuImages);
    }

    /** 관리자 전용: 베네핏 파트너 정보 삭제 권한 체크는 컨트롤러에서 @PreAuthorize로 처리 */
    public RsData<?> deletePartner(Long partnerId) {
        return benefitPartnerService.deleteBenefitPartnerByAdmin(partnerId);
    }

    public RsData<List<FriendsEditInformationResponse>> getEditRequestList(String status) {
        List<FriendsEditInformation> requests = benefitPartnerService.getAdminEditRequests(status);

        List<FriendsEditInformationResponse> response =
                requests.stream()
                        .map(req -> FriendsEditInformationResponse.from(req, fileStorageService))
                        .toList();

        return new RsData<>("200", "정보 수정 요청 목록 조회 성공", response);
    }

    public RsData<Void> changeEditRequestStatus(Long requestId, String status, String reason) {
        benefitPartnerService.updateRequestStatus(requestId, status, reason);
        return new RsData<>("200", "상태 변경 완료", null);
    }

    @Transactional
    public RsData<Void> changePromotedStatus(Long partnerId, boolean isPromoted) {
        benefitPartnerService.updatePromotedStatus(partnerId, isPromoted);

        String message = isPromoted ? "홍보 대상으로 설정되었습니다." : "홍보 대상에서 해제되었습니다.";
        return new RsData<>("200", message, null);
    }
}
