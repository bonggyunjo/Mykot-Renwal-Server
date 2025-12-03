package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.domain.joboffer.dto.response.JobOfferDetailResponse;
import com.mrpd.server.domain.joboffer.service.JobOfferService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminJobOfferService {

    private final JobOfferService jobOfferService;

    /**
     * 관리자 전용: 구인 정보 목록 조회
     * Status에 상관없이 모든 구인 정보를 조회합니다.
     */
    public RsData<List<JobOfferDetailResponse>> getJobOfferList() {
        return jobOfferService.getAllJobOfferByAdmin();
    }

    /**
     * 관리자 전용: 구인 정보 상세 조회
     * 조회수 증가 없이 조회합니다.
     */
    public RsData<JobOfferDetailResponse> getJobOfferDetail(Long offerId) {
        return jobOfferService.getJobOfferDetailForAdmin(offerId);
    }

    /**
     * 관리자 전용: 구인 정보 상태 변경
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<JobOfferDetailResponse> changeJobOfferStatus(Long offerId, Status newStatus) {
        return jobOfferService.changeStatus(offerId, newStatus);
    }

    /**
     * 관리자 전용: 구인 정보 수정
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<JobOfferDetailResponse> updateJobOffer(Long offerId, CreateJobOfferRequest request) {
        return jobOfferService.updateJobOfferByAdmin(offerId, request);
    }

    /**
     * 관리자 전용: 구인 정보 삭제
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<?> deleteJobOffer(Long offerId) {
        return jobOfferService.deleteJobOfferByAdmin(offerId);
    }
}
