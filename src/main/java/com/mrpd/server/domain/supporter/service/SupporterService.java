package com.mrpd.server.domain.supporter.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.*;
import com.mrpd.server.domain.supporter.mapper.SupporterMapper;
import com.mrpd.server.domain.supporter.repository.CategoryRepository;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupporterService {

    private final SupporterRepository supporterRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SupporterMapper supporterMapper;
    private final FileStorageService fileStorageService;

    @Transactional
    public void apply(
            Long userId,
            SupporterRequest request,
            MultipartFile profileImage,
            List<MultipartFile> attachmentFiles) {

        validateAvailability(request);

        Optional<Supporter> existingSupporter = supporterRepository.findByUserId(userId);

        if (existingSupporter.isPresent()) {
            Status currentStatus = existingSupporter.get().getStatus();

            if (currentStatus == Status.PENDING || currentStatus == Status.APPROVED) {
                throw new BusinessLogicException(ExceptionCode.ALREADY_APPLIED_SUPPORTER);
            }

            if (currentStatus == Status.REJECTED) {
                supporterRepository.delete(existingSupporter.get());
                supporterRepository.flush();
            }
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        Supporter supporter = supporterMapper.toEntity(request);

        supporter.setUser(user);
        supporter.setStatus(Status.PENDING);
        supporter.setPartnerType(PartnerType.valueOf(request.getPartnerType().toUpperCase()));

        if (profileImage != null && !profileImage.isEmpty()) {
            supporter.setProfileImageUrl(fileStorageService.saveProfileImage(profileImage));
        }

        if (supporter.getPartnerType() == PartnerType.STUDENT) {
            supporter.setUniversity(request.getUniversity());
            supporter.setMajor(request.getMajor());
        } else {
            supporter.setJobTitle(request.getJobTitle());
            supporter.setLicenseName(request.getLicenseName());
            supporter.setServiceRate(request.getServiceRate());
            supporter.setRateType(request.getRateType());
            supporter.setBankName(request.getBankName());
            supporter.setAccountNumber(request.getAccountNumber());
            supporter.setAccountHolder(request.getAccountHolder());
        }

        // 7. 언어 목록 설정
        if (request.getLanguages() != null) {
            Set<SupporterLanguage> languages = request.getLanguages().stream()
                    .map(l -> new SupporterLanguage(l.getLanguageCode(), l.getLevel()))
                    .collect(Collectors.toSet());
            supporter.setLanguages(languages);
        }

        // 8. 카테고리(분야) 목록 설정
        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            List<Category> categoryList = categoryRepository.findAllById(request.getCategoryIds());
            supporter.setCategories(new LinkedHashSet<>(categoryList));
        }

        // 9. 증빙 서류/자격증 첨부 파일 저장
        if (attachmentFiles != null && !attachmentFiles.isEmpty()) {
            for (MultipartFile file : attachmentFiles) {
                String fileUrl = fileStorageService.saveExpertDocument(file);
                SupporterAttachment attachment = SupporterAttachment.builder()
                        .supporter(supporter)
                        .fileUrl(fileUrl)
                        .fileName(file.getOriginalFilename())
                        .fileType(supporter.getPartnerType() == PartnerType.STUDENT ? "PROOF" : "LICENSE")
                        .build();
                supporter.getAttachments().add(attachment);
            }
        }

        // 10. 최종 저장
        supporterRepository.save(supporter);
    }

    /**
     * 활동 가능 요일 및 시간대 유효성 검사
     */
    private void validateAvailability(SupporterRequest request) {
        // 평일 가능 선택 시 검증
        if (request.isWeekdayAvailable()) {
            // 요일 리스트 확인
            if (request.getWeekdayDays() == null || request.getWeekdayDays().isEmpty()) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
            // 시간 입력 및 선후 관계 확인
            if (request.getWeekdayStartTime() == null || request.getWeekdayEndTime() == null) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
            LocalTime start = LocalTime.parse(request.getWeekdayStartTime());
            LocalTime end = LocalTime.parse(request.getWeekdayEndTime());
            if (start.isAfter(end) || start.equals(end)) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
        }

        // 주말 가능 선택 시 검증
        if (request.isWeekendAvailable()) {
            // 요일 리스트 확인
            if (request.getWeekendDays() == null || request.getWeekendDays().isEmpty()) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
            // 시간 입력 및 선후 관계 확인
            if (request.getWeekendStartTime() == null || request.getWeekendEndTime() == null) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
            LocalTime start = LocalTime.parse(request.getWeekendStartTime());
            LocalTime end = LocalTime.parse(request.getWeekendEndTime());
            if (start.isAfter(end) || start.equals(end)) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
        }
    }

    public List<SupporterResponse> getAllApplications(Status status) {
        return getAllApplications(status, null);
    }

    public List<SupporterResponse> getAllApplications(Status status, String search) {
        List<Supporter> supporters;
        if (search != null && !search.trim().isEmpty()) {
            supporters = supporterRepository.findApprovedMatesWithSearch(status, search);
        } else {
            supporters = (status != null)
                    ? supporterRepository.findAllByStatusOrderByCreatedAtDesc(status)
                    : supporterRepository.findAll();
        }

        return supporters.stream()
                .distinct()
                .map(this::convertToResponseWithFullUrls)
                .collect(Collectors.toList());
    }

    public SupporterResponse getApplication(Long id) {
        Supporter supporter = supporterRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));
        return convertToResponseWithFullUrls(supporter);
    }

    private SupporterResponse convertToResponseWithFullUrls(Supporter supporter) {
        SupporterResponse response = supporterMapper.toResponse(supporter);
        if (supporter.getProfileImageUrl() != null) {
            response.setProfileImageUrl(
                    fileStorageService.getProfileImageUrl(supporter.getProfileImageUrl()));
        }
        return response;
    }

    @Transactional
    public void evaluate(Long id, Status status, String comment) {
        Supporter supporter = supporterRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

        supporter.setStatus(status);
        supporter.setAdminComment(comment);

        if (status == Status.APPROVED) {
            User user = supporter.getUser();
            user.getRoles().add(Role.SUPPORTER);
            userRepository.save(user);
        }
    }

    public List<SupporterResponse.CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(supporterMapper::toCategoryDto)
                .collect(Collectors.toList());
    }

    public SupporterResponse getApprovedMateDetail(Long id) {
        Supporter supporter = supporterRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

        if (supporter.getStatus() != Status.APPROVED) {
            throw new BusinessLogicException(ExceptionCode.SUPPORTER_NOT_APPROVED);
        }

        SupporterResponse response = convertToResponseWithFullUrls(supporter);

        // 보안 처리: 상세 조회 시 계좌 정보 및 관리자 메모는 숨김
        response.setBankName(null);
        response.setAccountNumber(null);
        response.setAccountHolder(null);
        response.setAdminComment(null);

        return response;
    }
}