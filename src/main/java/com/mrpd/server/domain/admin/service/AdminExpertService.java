package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.expert.dto.response.ExpertDetailResponse;
import com.mrpd.server.domain.expert.service.ExpertService;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminExpertService {

    private final ExpertService expertService;

    public RsData<List<ExpertDetailResponse>> getExpertList(){

        return expertService.getAllExperts();
    }

    /**
     * 관리자 전용: 전문가 상태 변경
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<ExpertDetailResponse> changeExpertStatus(Long expertId, Status newStatus) {
        return expertService.changeStatus(expertId, newStatus);
    }
}
