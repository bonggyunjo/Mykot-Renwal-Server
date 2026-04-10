package com.mrpd.server.domain.supporter.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.post.service.PostService;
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
import org.springframework.beans.factory.annotation.Value;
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
    private final PostService postService;
    private final RouteRepository routeRepository;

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

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        Supporter supporter = supporterMapper.toEntity(request);

        supporter.setUser(user);
        supporter.setStatus(Status.PENDING);
        supporter.setPartnerType(PartnerType.valueOf(request.getPartnerType().toUpperCase()));

        if (profileImage != null && !profileImage.isEmpty()) {
            supporter.setProfileImageUrl(fileStorageService.saveProfileImage(profileImage));
        }

        if (supporter.getPartnerType() == PartnerType.STUDENT) {
            supporter.setUniversity(request.getUniversity());
        } else {
            supporter.setJobTitle(request.getJobTitle());
        }

        supporter.setServiceRate(request.getServiceRate());
        supporter.setRateType(request.getRateType());
        supporter.setBankName(request.getBankName());
        supporter.setAccountNumber(request.getAccountNumber());
        supporter.setAccountHolder(request.getAccountHolder());
        supporter.setSns(request.getSns());

        if (request.getLanguages() != null) {
            Set<SupporterLanguage> languages =
                    request.getLanguages().stream()
                            .map(l -> new SupporterLanguage(l.getLanguageCode(), l.getLevel()))
                            .collect(Collectors.toSet());
            supporter.setLanguages(languages);
        }

        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            List<Category> categoryList = categoryRepository.findAllById(request.getCategoryIds());
            supporter.setCategories(new LinkedHashSet<>(categoryList));
        }

        if (attachmentFiles != null && !attachmentFiles.isEmpty()) {
            for (MultipartFile file : attachmentFiles) {
                String fileUrl = fileStorageService.saveExpertDocument(file);
                SupporterAttachment attachment =
                        SupporterAttachment.builder()
                                .supporter(supporter)
                                .fileUrl(fileUrl)
                                .fileName(file.getOriginalFilename())
                                .fileType(
                                        supporter.getPartnerType() == PartnerType.STUDENT
                                                ? "PROOF"
                                                : "LICENSE")
                                .build();
                supporter.getAttachments().add(attachment);
            }
        }
        supporterRepository.save(supporter);
    }

    private void validateAvailability(SupporterRequest request) {
        if (request.isWeekdayAvailable()) {
            if (request.getWeekdayDays() == null || request.getWeekdayDays().isEmpty()) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
            if (request.getWeekdayStartTime() == null || request.getWeekdayEndTime() == null) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
            LocalTime start = LocalTime.parse(request.getWeekdayStartTime());
            LocalTime end = LocalTime.parse(request.getWeekdayEndTime());
            if (start.isAfter(end) || start.equals(end)) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
        }

        if (request.isWeekendAvailable()) {
            if (request.getWeekendDays() == null || request.getWeekendDays().isEmpty()) {
                throw new BusinessLogicException(ExceptionCode.INVALID_TIME_RANGE);
            }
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

    public SupporterResponse getMyApplication(Long userId) {
        Supporter supporter =
                supporterRepository
                        .findByUserId(userId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

        return convertToResponseWithFullUrls(supporter);
    }

    public List<SupporterResponse> getAllApplications(Status status) {
        return getAllApplications(status, null, null);
    }

    public List<SupporterResponse> getAllApplications(
            Status status, String search, String duration) {
        List<Supporter> supporters;

        GuidingDuration durationEnum =
                (duration != null && !duration.trim().isEmpty())
                        ? GuidingDuration.valueOf(duration.toUpperCase())
                        : null;

        if ((search != null && !search.trim().isEmpty()) || durationEnum != null) {
            supporters =
                    supporterRepository.findApprovedMatesWithSearch(status, search, durationEnum);
        } else {
            supporters =
                    (status != null)
                            ? supporterRepository.findAllByStatusOrderByCreatedAtDesc(status)
                            : supporterRepository.findAll();
        }

        return supporters.stream()
                .distinct()
                .map(this::convertToResponseWithFullUrls)
                .collect(Collectors.toList());
    }

    public SupporterResponse getApplication(Long id) {
        Supporter supporter =
                supporterRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));
        return convertToResponseWithFullUrls(supporter);
    }

    @Value("${custom.site.backUrl:}")
    private String baseUrl;

    private SupporterResponse convertToResponseWithFullUrls(Supporter supporter) {
        SupporterResponse response = supporterMapper.toResponse(supporter);
        response.setAverageRating(postService.getMateAverageRating(supporter.getId()));
        response.setReviewCount(postService.getMateReviewCount(supporter.getId()));
        if (supporter.getProfileImageUrl() != null) {
            response.setProfileImageUrl(
                    fileStorageService.getProfileImageUrl(supporter.getProfileImageUrl()));
        }
        if (response.getAttachments() != null && !response.getAttachments().isEmpty()) {
            response.getAttachments()
                    .forEach(
                            attachment -> {
                                String fullUrl =
                                        String.format(
                                                "%s/api/v1/files/expert-documents/%s",
                                                baseUrl, attachment.getFileUrl());
                                attachment.setFileUrl(fullUrl);
                            });
        }
        return response;
    }

    @Transactional
    public void evaluate(Long id, Status status, String comment) {
        Supporter supporter =
                supporterRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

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
        Supporter supporter =
                supporterRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

        List<Route> myRoutes =
                routeRepository.findByUserIdOrderByIdDesc(supporter.getUser().getId());

        if (supporter.getStatus() != Status.APPROVED) {
            throw new BusinessLogicException(ExceptionCode.SUPPORTER_NOT_APPROVED);
        }

        SupporterResponse response = convertToResponseWithFullUrls(supporter);

        response.setBankName(null);
        response.setAccountNumber(null);
        response.setAccountHolder(null);
        response.setAdminComment(null);

        response.setAverageRating(postService.getMateAverageRating(id));
        response.setReviewCount(postService.getMateReviewCount(id));

        if (myRoutes != null) {
            List<SupporterResponse.RouteDto> routeDtos =
                    myRoutes.stream()
                            .limit(3)
                            .map(
                                    route ->
                                            SupporterResponse.RouteDto.builder()
                                                    .id(route.getId())
                                                    .title(route.getTitle())
                                                    .build())
                            .collect(Collectors.toList());

            response.setRoutes(routeDtos);
        }

        return response;
    }

    @Transactional
    public void update(
            Long userId,
            SupporterRequest request,
            MultipartFile profileImage,
            List<MultipartFile> attachmentFiles) {

        Supporter supporter =
                supporterRepository
                        .findByUserId(userId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

        validateAvailability(request);

        if (profileImage != null && !profileImage.isEmpty()) {
            String oldImageKey = supporter.getProfileImageUrl();
            if (oldImageKey != null && !oldImageKey.isEmpty()) {
                fileStorageService.deleteProfileImage(oldImageKey);
            }
            supporter.setProfileImageUrl(fileStorageService.saveProfileImage(profileImage));
        }

        supporterMapper.updateFromRequest(request, supporter);

        supporter.setPartnerType(PartnerType.valueOf(request.getPartnerType().toUpperCase()));

        if (request.getCategoryIds() != null) {
            List<Category> categoryList = categoryRepository.findAllById(request.getCategoryIds());
            supporter.getCategories().clear();
            supporter.getCategories().addAll(categoryList);
        }

        if (request.getLanguages() != null) {
            Set<SupporterLanguage> languages =
                    request.getLanguages().stream()
                            .map(l -> new SupporterLanguage(l.getLanguageCode(), l.getLevel()))
                            .collect(Collectors.toSet());
            supporter.getLanguages().clear();
            supporter.getLanguages().addAll(languages);
        }

        if (attachmentFiles != null && !attachmentFiles.isEmpty()) {
            for (MultipartFile file : attachmentFiles) {
                String fileUrl = fileStorageService.saveExpertDocument(file);
                SupporterAttachment attachment =
                        SupporterAttachment.builder()
                                .supporter(supporter)
                                .fileUrl(fileUrl)
                                .fileName(file.getOriginalFilename())
                                .fileType(
                                        supporter.getPartnerType() == PartnerType.STUDENT
                                                ? "PROOF"
                                                : "LICENSE")
                                .build();
                supporter.getAttachments().add(attachment);
            }
        }

        supporter.setStatus(Status.PENDING);
        supporter.setAdminComment("정보 수정으로 인한 재심사 진행 중");

        supporterRepository.save(supporter);
    }
}
