package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.expert.dto.request.CreateExpertRequest;
import com.mrpd.server.domain.expert.dto.response.ExpertDetailResponse;
import com.mrpd.server.domain.expert.service.ExpertService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminExpertService {

    private final ExpertService expertService;

    /**
     * 관리자 전용: 모든 상태의 전문가 목록 조회
     * Status에 상관없이 모든 전문가를 조회합니다.
     */
    public RsData<List<ExpertDetailResponse>> getExpertList(){
        return expertService.getAllExpertsByAdmin();
    }

    /**
     * 관리자 전용: 전문가 상세 조회
     * Status에 상관없이 모든 상태의 전문가를 조회할 수 있습니다.
     */
    public RsData<ExpertDetailResponse> getExpertDetail(Long expertId) {
        return expertService.getExpertDetailByAdmin(expertId);
    }

    /**
     * 관리자 전용: 전문가 상태 변경
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<ExpertDetailResponse> changeExpertStatus(Long expertId, Status newStatus) {
        return expertService.changeStatus(expertId, newStatus);
    }

    /**
     * 관리자 전용: 전문가 정보 수정
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<ExpertDetailResponse> updateExpert(Long expertId, CreateExpertRequest request) {
        return expertService.updateExpertByAdmin(expertId, request);
    }

    /**
     * 관리자 전용: 전문가 정보 삭제
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<?> deleteExpert(Long expertId) {
        return expertService.deleteExpertByAdmin(expertId);
    }
}
