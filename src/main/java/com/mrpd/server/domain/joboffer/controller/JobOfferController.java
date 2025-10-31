package com.mrpd.server.domain.joboffer.controller;

import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.domain.joboffer.service.JobOfferService;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 구인 정보(JobOffer) 관련 API를 제공하는 컨트롤러
 * 구인 정보의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/job-offer")
@RequiredArgsConstructor
public class JobOfferController {

    private final JobOfferService jobOfferService;

    /**
     * 새로운 구인 정보를 생성합니다.
     *
     * @param request 구인 정보 생성 요청 데이터 (회사명, 연락처, 지역, 직종, 제목 등)
     * @return 생성된 구인 정보 응답 데이터
     */
    @PostMapping()
    public RsData<?> createJobOffer(@RequestBody CreateJobOfferRequest request){
        return jobOfferService.createJobOffer(request);
    }

    /**
     * 등록된 모든 구인 정보를 조회합니다.
     *
     * @return 모든 구인 정보 리스트 응답 데이터
     */
    @GetMapping()
    public RsData<?> getAll(){
        return jobOfferService.getAllJobOffer();
    }

    /**
     * 특정 구인 정보의 상세 내용을 조회합니다.
     * 조회 시 조회수가 1 증가합니다.
     *
     * @param offerId 조회할 구인 정보의 ID
     * @return 구인 정보 상세 응답 데이터
     */
    @GetMapping("/{offerId}")
    public RsData<?> getDetailOfJobOffer(@PathVariable("offerId") Long offerId){
        return jobOfferService.getJobOfferDetail(offerId);
    }

    /**
     * 특정 구인 정보를 수정합니다.
     *
     * @param offerId 수정할 구인 정보의 ID
     * @param request 구인 정보 수정 요청 데이터
     * @return 수정된 구인 정보 응답 데이터
     */
    @PutMapping("/{offerId}")
    public RsData<?> updateJobOffer(@PathVariable("offerId") Long offerId, @RequestBody CreateJobOfferRequest request){
        return jobOfferService.updateJobOffer(offerId, request);
    }

    /**
     * 특정 구인 정보를 삭제합니다.
     *
     * @param offerId 삭제할 구인 정보의 ID
     * @return 삭제 성공 응답 (204 No Content)
     */
    @DeleteMapping("/{offerId}")
    public ResponseEntity<Void> deleteJobOffer(@PathVariable("offerId") Long offerId){
        return jobOfferService.deleteJobOffer(offerId);
    }
}
