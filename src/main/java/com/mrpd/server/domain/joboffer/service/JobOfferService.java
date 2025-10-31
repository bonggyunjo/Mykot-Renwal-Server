package com.mrpd.server.domain.joboffer.service;

import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.domain.joboffer.dto.response.AllJobOfferResponse;
import com.mrpd.server.domain.joboffer.dto.response.CreateJobOfferResponse;
import com.mrpd.server.domain.joboffer.entity.JobOffer;
import com.mrpd.server.domain.joboffer.entity.WorkType;
import com.mrpd.server.domain.joboffer.repository.JobOfferRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
public class JobOfferService {

    private final JobOfferRepository jobOfferRepository;

    @Transactional
    public RsData<?> createJobOffer(CreateJobOfferRequest request){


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
                .workType(getWorkTypeFromValue(request.getWorkType()))
                .build());

        CreateJobOfferResponse response = CreateJobOfferResponse.builder()
                .created_at(saved.getCreatedAt())
                .id(saved.getId())
                .content(saved.getContent())
                .title(saved.getTitle())
                .build();

        return new RsData<>("201", "구인 정보가 등록되었습니다",response);
    }

    public RsData<?> getAllJobOffer(){

        List<JobOffer> JobOffers = jobOfferRepository.findAll();

        List<AllJobOfferResponse> response = JobOffers.stream().map(jobOffer -> AllJobOfferResponse.builder()
                .id(jobOffer.getId())
                .content(jobOffer.getContent())
                .createdAt(jobOffer.getCreatedAt())
                .region(jobOffer.getRegion())
                .title(jobOffer.getTitle())
                .languageLevel(jobOffer.getLanguageLevel())
                .viewCount(jobOffer.getViewCount())
                .visaConditions(jobOffer.getVisaConditions())
                .workType(jobOffer.getWorkType().getDisplayName())
                .contactEmail(jobOffer.getContactEmail())
                .applyLink(jobOffer.getApplyLink())
                .companyName(jobOffer.getCompanyName())
                .applyEmail(jobOffer.getApplyEmail())
                .build()

        ).toList();

        return new RsData<>("200", "모든 구인 정보 조회에 성공하였습니다.", response);
    }

    @Transactional
    public RsData<?> updateJobOffer(Long offerId, CreateJobOfferRequest request){

        JobOffer update = getJobOfferByIdOrThrow(offerId);

        update.setApplyEmail(request.getApplyEmail());
        update.setContent(request.getContent());
        update.setRegion(request.getRegion());
        update.setTitle(request.getTitle());
        update.setCompanyName(request.getCompanyName());
        update.setApplyLink(request.getApplyLink());
        update.setContactEmail(request.getContactEmail());
        update.setLanguageLevel(request.getLanguageLevel());
        update.setVisaConditions(request.getVisaConditions());
        update.setWorkType(getWorkTypeFromValue(request.getWorkType()));

        AllJobOfferResponse response = AllJobOfferResponse.builder()
                .id(update.getId())
                .title(update.getTitle())
                .region(update.getRegion())
                .companyName(update.getCompanyName())
                .workType(update.getWorkType().getDisplayName())
                .languageLevel(update.getLanguageLevel())
                .build();

        return new RsData<>("200", "구인 정보 업데이트에 성공하였습니다.", response);
    }

    @Transactional
    public ResponseEntity<Void> deleteJobOffer(Long offerId){

        JobOffer jobOffer = getJobOfferByIdOrThrow(offerId);

        jobOfferRepository.delete(jobOffer);

        return ResponseEntity.noContent().build();
    }

    private JobOffer getJobOfferByIdOrThrow(Long id) {
        return jobOfferRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.JOB_OFFER_NOT_FOUND));
    }

    private WorkType getWorkTypeFromValue(String workTypeValue) {
        try {
            return WorkType.fromValue(workTypeValue);
        } catch (IllegalArgumentException e) {
            log.warn("잘못된 WorkType 값: {}", workTypeValue);
            throw new BusinessLogicException(ExceptionCode.INVALID_WORK_TYPE);
        }
    }
}
