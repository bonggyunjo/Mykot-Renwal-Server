package com.mrpd.server.domain.joboffer.service;

import com.mrpd.server.domain.joboffer.dto.request.CreateJobOfferRequest;
import com.mrpd.server.domain.joboffer.dto.response.CreateJobOfferResponse;
import com.mrpd.server.domain.joboffer.dto.response.JobOfferDetailResponse;
import com.mrpd.server.domain.joboffer.entity.JobOffer;
import com.mrpd.server.domain.joboffer.entity.WorkType;
import com.mrpd.server.domain.joboffer.repository.JobOfferRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * 구인 정보(JobOffer) 관련 비즈니스 로직을 처리하는 서비스 클래스 구인 정보의 생성, 조회, 수정, 삭제 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JobOfferService {

    private final JobOfferRepository jobOfferRepository;
    private final UserService userService;

    /**
     * 새로운 구인 정보를 생성합니다.
     *
     * @param request 구인 정보 생성 요청 데이터
     * @param userId 구인 정보를 작성할 사용자의 ID
     * @return 생성된 구인 정보 응답 데이터 (201 상태 코드)
     */
    @Transactional
    public RsData<CreateJobOfferResponse> createJobOffer(
            CreateJobOfferRequest request, Long userId) {

        User user = userService.findById(userId);

        JobOffer saved =
                jobOfferRepository.save(
                        JobOffer.builder()
                                .applyEmailOrLink(request.getApplyEmailOrLink())
                                .title(request.getTitle())
                                .region(request.getRegion())
                                .companyName(request.getCompanyName())
                                .contactEmail(request.getContactEmail())
                                .content(request.getContent())
                                .visaConditions(request.getVisaConditions())
                                .languageLevel(request.getLanguageLevel())
                                .user(user)
                                .status(Status.PENDING)
                                .workType(getWorkTypeFromValue(request.getWorkType()))
                                .viewCount(0)
                                .build());

        CreateJobOfferResponse response =
                CreateJobOfferResponse.builder()
                        .created_at(saved.getCreatedAt())
                        .id(saved.getId())
                        .content(saved.getContent())
                        .title(saved.getTitle())
                        .build();

        return new RsData<>("201", "구인 정보가 등록되었습니다", response);
    }

    /**
     * 등록된 모든 구인 정보를 조회합니다. 상태가 APPROVED인 구인 정보만 조회됩니다.
     *
     * @return 승인된 구인 정보 리스트 응답 데이터 (200 상태 코드)
     */
    @Transactional
    public RsData<List<JobOfferDetailResponse>> getAllJobOffer() {
        List<JobOffer> JobOffers = jobOfferRepository.findByStatus(Status.APPROVED);

        List<JobOfferDetailResponse> response =
                JobOffers.stream()
                        .map(
                                jobOffer ->
                                        JobOfferDetailResponse.builder()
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
                                                .companyName(jobOffer.getCompanyName())
                                                .applyEmailOrLink(jobOffer.getApplyEmailOrLink())
                                                .status(jobOffer.getStatus())
                                                .build())
                        .toList();

        return new RsData<>("200", "승인된 구인 정보 조회에 성공하였습니다.", response);
    }

    /**
     * 특정 구인 정보의 상세 내용을 조회합니다. 조회 시 조회수가 자동으로 1 증가합니다.
     *
     * @param offerId 조회할 구인 정보의 ID
     * @return 구인 정보 상세 응답 데이터 (200 상태 코드)
     * @throws BusinessLogicException 구인 정보를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<JobOfferDetailResponse> getJobOfferDetail(Long offerId) {
        JobOffer jobOffer = getJobOfferByIdOrThrow(offerId);

        jobOffer.setViewCount(jobOffer.getViewCount() + 1);

        JobOfferDetailResponse response =
                JobOfferDetailResponse.builder()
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
                        .companyName(jobOffer.getCompanyName())
                        .applyEmailOrLink(jobOffer.getApplyEmailOrLink())
                        .status(jobOffer.getStatus())
                        .build();

        return new RsData<>("200", "해당 구인 정보 조회에 성공하였습니다.", response);
    }

    /**
     * 특정 구인 정보를 수정합니다. 작성자만 수정할 수 있으며, 작성자가 아닌 경우 예외가 발생합니다.
     *
     * @param offerId 수정할 구인 정보의 ID
     * @param request 구인 정보 수정 요청 데이터
     * @param userId 요청한 사용자의 ID (작성자 확인용)
     * @return 수정된 구인 정보 응답 데이터 (200 상태 코드)
     * @throws BusinessLogicException 구인 정보를 찾을 수 없거나 작성자가 아닌 경우
     */
    @Transactional
    public RsData<JobOfferDetailResponse> updateJobOffer(
            Long offerId, CreateJobOfferRequest request, Long userId) {
        JobOffer update = getJobOfferByIdOrThrow(offerId);

        if (isOwner(update, userId)) {
            update.setContent(request.getContent());
            update.setRegion(request.getRegion());
            update.setTitle(request.getTitle());
            update.setCompanyName(request.getCompanyName());
            update.setApplyEmailOrLink(request.getApplyEmailOrLink());
            update.setContactEmail(request.getContactEmail());
            update.setLanguageLevel(request.getLanguageLevel());
            update.setVisaConditions(request.getVisaConditions());
            update.setWorkType(getWorkTypeFromValue(request.getWorkType()));

            JobOfferDetailResponse response =
                    JobOfferDetailResponse.builder()
                            .id(update.getId())
                            .title(update.getTitle())
                            .region(update.getRegion())
                            .companyName(update.getCompanyName())
                            .workType(update.getWorkType().getDisplayName())
                            .languageLevel(update.getLanguageLevel())
                            .build();

            return new RsData<>("200", "구인 정보 업데이트에 성공하였습니다.", response);
        } else {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    /**
     * 특정 구인 정보를 삭제합니다. 작성자만 삭제할 수 있으며, 작성자가 아닌 경우 예외가 발생합니다.
     *
     * @param offerId 삭제할 구인 정보의 ID
     * @param userId 요청한 사용자의 ID (작성자 확인용)
     * @return 삭제 성공 응답 (204 No Content)
     * @throws BusinessLogicException 구인 정보를 찾을 수 없거나 작성자가 아닌 경우
     */
    @Transactional
    public ResponseEntity<Void> deleteJobOffer(Long offerId, Long userId) {
        JobOffer jobOffer = getJobOfferByIdOrThrow(offerId);

        if (isOwner(jobOffer, userId)) {
            jobOfferRepository.delete(jobOffer);
            return ResponseEntity.noContent().build();
        } else {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }
    }

    /**
     * ID로 구인 정보를 조회합니다. 조회 실패 시 예외를 발생시킵니다.
     *
     * @param id 조회할 구인 정보의 ID
     * @return 조회된 구인 정보 엔티티
     * @throws BusinessLogicException 구인 정보를 찾을 수 없는 경우
     */
    private JobOffer getJobOfferByIdOrThrow(Long id) {
        return jobOfferRepository
                .findById(id)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.JOB_OFFER_NOT_FOUND));
    }

    /**
     * 문자열 값을 WorkType enum으로 변환합니다.
     *
     * @param workTypeValue 변환할 WorkType 문자열 값
     * @return 변환된 WorkType enum 값
     * @throws BusinessLogicException 유효하지 않은 WorkType 값인 경우
     */
    private WorkType getWorkTypeFromValue(String workTypeValue) {
        try {
            return WorkType.fromValue(workTypeValue);
        } catch (IllegalArgumentException e) {
            log.warn("잘못된 WorkType 값: {}", workTypeValue);
            throw new BusinessLogicException(ExceptionCode.INVALID_WORK_TYPE);
        }
    }

    /**
     * 구인 정보의 작성자인지 확인합니다.
     *
     * @param jobOffer 확인할 구인 정보 엔티티
     * @param userId 확인할 사용자의 ID
     * @return 작성자이면 true, 아니면 false
     */
    private boolean isOwner(JobOffer jobOffer, Long userId) {
        return jobOffer.getUser().getId().equals(userId);
    }

    /**
     * 구인 정보의 상태를 변경합니다.
     *
     * @param offerId 상태를 변경할 구인 정보의 ID
     * @param newStatus 변경할 새로운 상태
     * @return 상태 변경된 구인 정보 응답 데이터
     * @throws BusinessLogicException 구인 정보를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<JobOfferDetailResponse> changeStatus(Long offerId, Status newStatus) {
        JobOffer jobOffer = getJobOfferByIdOrThrow(offerId);

        // 상태 변경
        jobOffer.setStatus(newStatus);

        // 응답 생성
        JobOfferDetailResponse response =
                JobOfferDetailResponse.builder()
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
                        .companyName(jobOffer.getCompanyName())
                        .applyEmailOrLink(jobOffer.getApplyEmailOrLink())
                        .status(jobOffer.getStatus())
                        .build();

        return new RsData<>("200", "구인 정보 상태가 변경되었습니다.", response);
    }

    /**
     * 관리자 전용: 구인 정보를 수정합니다. 작성자 체크 없이 수정 가능합니다.
     *
     * @param offerId 수정할 구인 정보의 ID
     * @param request 구인 정보 수정 요청 데이터
     * @return 수정된 구인 정보 응답 데이터
     * @throws BusinessLogicException 구인 정보를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<JobOfferDetailResponse> updateJobOfferByAdmin(
            Long offerId, CreateJobOfferRequest request) {
        JobOffer jobOffer = getJobOfferByIdOrThrow(offerId);

        jobOffer.setContent(request.getContent());
        jobOffer.setRegion(request.getRegion());
        jobOffer.setTitle(request.getTitle());
        jobOffer.setCompanyName(request.getCompanyName());
        jobOffer.setApplyEmailOrLink(request.getApplyEmailOrLink());
        jobOffer.setContactEmail(request.getContactEmail());
        jobOffer.setLanguageLevel(request.getLanguageLevel());
        jobOffer.setVisaConditions(request.getVisaConditions());
        jobOffer.setWorkType(getWorkTypeFromValue(request.getWorkType()));

        JobOfferDetailResponse response =
                JobOfferDetailResponse.builder()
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
                        .companyName(jobOffer.getCompanyName())
                        .applyEmailOrLink(jobOffer.getApplyEmailOrLink())
                        .status(jobOffer.getStatus())
                        .build();

        return new RsData<>("200", "구인 정보가 수정되었습니다.", response);
    }

    /**
     * 관리자 전용: 구인 정보를 삭제합니다. 작성자 체크 없이 삭제 가능합니다.
     *
     * @param offerId 삭제할 구인 정보의 ID
     * @return 삭제 성공 응답
     * @throws BusinessLogicException 구인 정보를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<?> deleteJobOfferByAdmin(Long offerId) {
        JobOffer jobOffer = getJobOfferByIdOrThrow(offerId);

        jobOfferRepository.delete(jobOffer);

        return new RsData<>("200", "구인 정보가 삭제되었습니다.", null);
    }

    /**
     * 관리자 전용: 구인 정보 상세 조회 조회수 증가 없이 조회합니다.
     *
     * @param offerId 조회할 구인 정보의 ID
     * @return 구인 정보 상세 응답 데이터 (200 상태 코드)
     * @throws BusinessLogicException 구인 정보를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<JobOfferDetailResponse> getJobOfferDetailForAdmin(Long offerId) {
        JobOffer jobOffer = getJobOfferByIdOrThrow(offerId);

        JobOfferDetailResponse response =
                JobOfferDetailResponse.builder()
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
                        .companyName(jobOffer.getCompanyName())
                        .applyEmailOrLink(jobOffer.getApplyEmailOrLink())
                        .status(jobOffer.getStatus())
                        .build();

        return new RsData<>("200", "해당 구인 정보 조회에 성공하였습니다.", response);
    }

    /**
     * 관리자 전용: 모든 상태의 구인 정보 목록 조회 Status에 상관없이 모든 구인 정보를 조회합니다.
     *
     * @return 모든 상태의 구인 정보 리스트 응답 데이터 (200 상태 코드)
     */
    @Transactional
    public RsData<List<JobOfferDetailResponse>> getAllJobOfferByAdmin() {
        List<JobOffer> JobOffers = jobOfferRepository.findAll();

        List<JobOfferDetailResponse> response =
                JobOffers.stream()
                        .map(
                                jobOffer ->
                                        JobOfferDetailResponse.builder()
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
                                                .companyName(jobOffer.getCompanyName())
                                                .applyEmailOrLink(jobOffer.getApplyEmailOrLink())
                                                .status(jobOffer.getStatus())
                                                .build())
                        .toList();

        return new RsData<>("200", "구인 정보 조회에 성공하였습니다.", response);
    }
}
