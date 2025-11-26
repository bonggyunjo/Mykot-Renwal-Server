package com.mrpd.server.domain.admin.service;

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
     * 관리자 전용: 구인 정보 상태 변경
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<JobOfferDetailResponse> changeJobOfferStatus(Long offerId, Status newStatus) {
        return jobOfferService.changeStatus(offerId, newStatus);
    }

    public RsData<List<JobOfferDetailResponse>> getJobOfferList() {
        return jobOfferService.getAllJobOffer();
    }
}
