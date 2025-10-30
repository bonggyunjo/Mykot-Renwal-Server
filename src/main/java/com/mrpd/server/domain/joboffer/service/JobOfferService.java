package com.mrpd.server.domain.joboffer.service;

import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.domain.joboffer.dto.response.CreateJobOfferResponse;
import com.mrpd.server.domain.joboffer.entity.JobOffer;
import com.mrpd.server.domain.joboffer.entity.WorkType;
import com.mrpd.server.domain.joboffer.repository.JobOfferRepository;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
public class JobOfferService {

    private final JobOfferRepository jobOfferRepository;

    @Transactional
    public RsData<?> createJoboffer(CreateJobOfferRequest request){

        // 근무 형태 변환시 올바르지 않은 값일 때 처리
        WorkType workType;
        try {
            workType = WorkType.fromValue(request.getWorkType());
        } catch (IllegalArgumentException e) {
            log.warn("잘못된 WorkType 값: {}", request.getWorkType());
            return new RsData<>("400", "유효하지 않은 근무 형태입니다.");
        }

        JobOffer saved = jobOfferRepository.save(JobOffer.builder()
                .applyEmail(request.getApplyEmail())
                .applyLink(request.getApplyLink())
                .title(request.getTitle())
                .region(request.getRegion())
                .companyName(request.getCompanyName())
                .contactEmail(request.getContactEmail())
                .content(request.getContent())
                .visaConditions(request.getVisaConditions())
                .languageLevel(request.getLanguageLevel())
                .workType(workType)
                .build());

        jobOfferRepository.save(saved);

        CreateJobOfferResponse response = CreateJobOfferResponse.builder()
                .content(saved.getContent())
                .title(saved.getTitle())
                .build();

        return new RsData<>("201", "구인 정보가 등록되었습니다",response);
    }


}
