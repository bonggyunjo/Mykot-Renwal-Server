package com.mrpd.server.domain.supporter.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mrpd.server.domain.bookmark.repository.BookMarkRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.notification.service.NotificationService;
import com.mrpd.server.domain.payment.repository.ReservationRepository;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.search.entity.IntegratedSearch;
import com.mrpd.server.domain.search.repository.IntegratedSearchRepository;
import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.*;
import com.mrpd.server.domain.supporter.mapper.SupporterMapper;
import com.mrpd.server.domain.supporter.repository.CategoryRepository;
import com.mrpd.server.domain.supporter.repository.LicenseMasterRepository;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.notification.DomainType;
import com.mrpd.server.global.rsdata.RsData;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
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
    private final LicenseMasterRepository licenseMasterRepository;
    private final IntegratedSearchRepository integratedSearchRepository;
    private final NotificationService notificationService;
    private final ReservationRepository reservationRepository;
    private final PostRepository postRepository;
    private final BookMarkRepository bookMarkRepository;

    @Transactional
    public void apply(
            Long userId,
            SupporterRequest request,
            MultipartFile profileImage,
            List<MultipartFile> attachmentFiles) {
        Supporter supporter = supporterMapper.toEntity(request);

        if (supporter.getCustomFeeRate() == null) {
            supporter.setCustomFeeRate(0.15);
        }

        if (request.getAvailableSchedules() != null && !request.getAvailableSchedules().isEmpty()) {
            Set<SupporterSchedule> schedules =
                    request.getAvailableSchedules().stream()
                            .map(
                                    sDto ->
                                            SupporterSchedule.builder()
                                                    .supporter(supporter)
                                                    .day(sDto.getDay())
                                                    .sessions(String.join(",", sDto.getSessions()))
                                                    .startTime(LocalTime.parse(sDto.getStartTime()))
                                                    .endTime(LocalTime.parse(sDto.getEndTime()))
                                                    .build())
                            .collect(Collectors.toSet());
            supporter.setSchedules(schedules);
        }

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
        supporter.setForeignServiceAvailable(request.isForeignServiceAvailable());
        supporter.setServiceRate(request.getServiceRate());
        supporter.setRateType(request.getRateType());
        supporter.setBankName(request.getBankName());
        supporter.setAccountNumber(request.getAccountNumber());
        supporter.setAccountHolder(request.getAccountHolder());
        if (request.getSns() != null && !request.getSns().isEmpty()) {
            supporter.setSns(String.join(",", request.getSns()));
        }

        if (request.getLanguages() != null) {
            Set<SupporterLanguage> languages =
                    request.getLanguages().stream()
                            .map(l -> new SupporterLanguage(l.getLanguageCode(), l.getLevel()))
                            .collect(Collectors.toSet());
            supporter.setLanguages(languages);
        }

        if (request.getCertifications() != null) {
            Set<SupporterCertification> certifications =
                    request.getCertifications().stream()
                            .map(
                                    c ->
                                            SupporterCertification.builder()
                                                    .type(c.getType())
                                                    .name(c.getName())
                                                    .score(c.getScore())
                                                    .date(c.getDate())
                                                    .issuer(c.getIssuer())
                                                    .certNo(c.getCertNo())
                                                    .build())
                            .collect(Collectors.toSet());
            supporter.setCertifications(certifications);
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

        if (request.getAdditionalOptions() != null && !request.getAdditionalOptions().isEmpty()) {
            List<SupporterOption> options =
                    request.getAdditionalOptions().stream()
                            .map(
                                    optDto ->
                                            SupporterOption.builder()
                                                    .supporter(supporter)
                                                    .name(optDto.getName())
                                                    .price(optDto.getPrice())
                                                    .build())
                            .collect(Collectors.toList());
            supporter.setAdditionalOptions(options);
        }

        supporterRepository.save(supporter);

        notificationService.sendNotificationToAdmins(
                DomainType.MATE,
                "새로운 로컬 메이트 신청",
                supporter.getName() + "님이 새로운 로컬 메이트 신청을 접수했습니다.");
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
        return getAllApplications(status, null, null, null);
    }

    public List<SupporterResponse> getAllApplications(
            Status status, String search, String duration, Long userId) {
        List<Supporter> supporters;

        GuidingDuration durationEnum =
                (duration != null && !duration.trim().isEmpty())
                        ? GuidingDuration.valueOf(duration.toUpperCase())
                        : null;

        if ((search != null && !search.trim().isEmpty()) || durationEnum != null) {
            supporters =
                    supporterRepository.findApprovedMatesWithSearchOrderByRouteExist(
                            status, search, durationEnum);
        } else {
            supporters =
                    (status != null)
                            ? supporterRepository.findAllByStatusOrderByRouteExistAndCreatedAtDesc(
                                    status)
                            : supporterRepository.findAll();
        }

        return supporters.stream()
                .distinct()
                .map(
                        supporter -> {
                            SupporterResponse response =
                                    this.convertToResponseWithFullUrls(supporter);
                            boolean isLiked = false;
                            if (userId != null && supporter.getId() != null) {
                                isLiked =
                                        bookMarkRepository
                                                .existsBySupporterIdAndUserIdAndIsActiveTrue(
                                                        supporter.getId(), userId);
                            }
                            response.setLiked(isLiked);
                            return response;
                        })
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

        long likeCount = bookMarkRepository.countBySupporterIdAndIsActiveTrue(supporter.getId());
        response.setLikeCount(likeCount);

        response.setNickname(supporter.getUser().getNickname());

        if (supporter.getUser() != null) {
            List<Route> myRoutes =
                    routeRepository.findByUserIdAndIsDraftFalseOrderByIdDesc(
                            supporter.getUser().getId());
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

                List<String> allRouteImages =
                        myRoutes.stream()
                                .map(Route::getCoverImagePath)
                                .filter(path -> path != null && !path.isBlank())
                                .map(fileStorageService::getRouteImageUrl)
                                .limit(4)
                                .toList();

                response.setRouteImagePaths(allRouteImages);
            }
        }

        if (supporter.getSchedules() != null && !supporter.getSchedules().isEmpty()) {
            List<SupporterResponse.ScheduleResponse> scheduleResponses =
                    supporter.getSchedules().stream()
                            .map(
                                    s ->
                                            SupporterResponse.ScheduleResponse.builder()
                                                    .day(s.getDay())
                                                    .sessions(
                                                            s.getSessions() != null
                                                                    ? Arrays.stream(
                                                                                    s.getSessions()
                                                                                            .split(
                                                                                                    ","))
                                                                            .filter(
                                                                                    str ->
                                                                                            !str
                                                                                                    .isBlank())
                                                                            .collect(
                                                                                    Collectors
                                                                                            .toList())
                                                                    : new ArrayList<>())
                                                    .startTime(s.getStartTime())
                                                    .endTime(s.getEndTime())
                                                    .build())
                            .collect(Collectors.toList());

            response.setAvailableSchedules(scheduleResponses);
        }
        if (supporter.getCertifications() != null && !supporter.getCertifications().isEmpty()) {
            List<SupporterResponse.CertificationResponse> certResponses =
                    supporter.getCertifications().stream()
                            .map(
                                    cert ->
                                            SupporterResponse.CertificationResponse.builder()
                                                    .type(cert.getType())
                                                    .name(cert.getName())
                                                    .score(cert.getScore())
                                                    .date(cert.getDate())
                                                    .issuer(cert.getIssuer())
                                                    .certNo(cert.getCertNo())
                                                    .build())
                            .toList();

            response.setCertifications(certResponses);
        }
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
        response.setForeignServiceAvailable(supporter.isForeignServiceAvailable());

        if (supporter.getAdditionalOptions() != null
                && !supporter.getAdditionalOptions().isEmpty()) {
            List<SupporterResponse.AdditionalOptionDto> optionResponses =
                    supporter.getAdditionalOptions().stream()
                            .map(
                                    opt ->
                                            SupporterResponse.AdditionalOptionDto.builder()
                                                    .name(opt.getName())
                                                    .price(opt.getPrice())
                                                    .build())
                            .collect(Collectors.toList());

            response.setAdditionalOptions(optionResponses);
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
            integratedSearchRepository
                    .findByDomainTypeAndDomainId("SUPPORTER", supporter.getId())
                    .ifPresentOrElse(
                            search -> {
                                search.updateFrom(supporter);
                                integratedSearchRepository.save(search);
                            },
                            () ->
                                    integratedSearchRepository.save(
                                            IntegratedSearch.from(supporter)));
        } else {
            integratedSearchRepository.deleteByDomainTypeAndDomainId(
                    "SUPPORTER", supporter.getId());
        }
    }

    public List<SupporterResponse.CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(supporterMapper::toCategoryDto)
                .collect(Collectors.toList());
    }

    public SupporterResponse getApprovedMateDetail(Long id, Long userId) {
        Supporter supporter =
                supporterRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

        List<Route> myRoutes =
                routeRepository.findByUserIdAndIsDraftFalseOrderByIdDesc(
                        supporter.getUser().getId());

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

        long likeCount = bookMarkRepository.countBySupporterIdAndIsActiveTrue(id);
        response.setLikeCount(likeCount);

        boolean isLiked = false;
        if (userId != null) {
            isLiked = bookMarkRepository.existsBySupporterIdAndUserIdAndIsActiveTrue(id, userId);
        }
        response.setLiked(isLiked);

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

        boolean isMajorInfoChanged = false;

        if (!Objects.equals(supporter.getServiceRate(), request.getServiceRate())
                || !Objects.equals(supporter.getRateType(), request.getRateType())) {
            isMajorInfoChanged = true;
        }

        if (request.getCertifications() != null) {
            if (supporter.getCertifications().size() != request.getCertifications().size()) {
                isMajorInfoChanged = true;
            } else {
                List<SupporterCertification> existingCerts =
                        new ArrayList<>(supporter.getCertifications());
                List<SupporterRequest.CertificationDto> requestCerts = request.getCertifications();

                for (int i = 0; i < requestCerts.size(); i++) {
                    SupporterRequest.CertificationDto req = requestCerts.get(i);
                    boolean isSame =
                            existingCerts.stream()
                                    .anyMatch(
                                            existing ->
                                                    Objects.equals(
                                                                    existing.getName(),
                                                                    req.getName())
                                                            && Objects.equals(
                                                                    existing.getScore(),
                                                                    req.getScore())
                                                            && Objects.equals(
                                                                    existing.getType(),
                                                                    req.getType())
                                                            && Objects.equals(
                                                                    existing.getCertNo(),
                                                                    req.getCertNo()));
                    if (!isSame) {
                        isMajorInfoChanged = true;
                        break;
                    }
                }
            }
        }

        if (profileImage != null && !profileImage.isEmpty()) {
            String oldImageKey = supporter.getProfileImageUrl();
            if (oldImageKey != null && !oldImageKey.isEmpty()) {
                fileStorageService.deleteProfileImage(oldImageKey);
            }
            supporter.setProfileImageUrl(fileStorageService.saveProfileImage(profileImage));
        }

        supporterMapper.updateFromRequest(request, supporter);
        supporter.setForeignServiceAvailable(request.isForeignServiceAvailable());

        if (request.getSns() != null) {
            String snsCombined =
                    request.getSns().stream()
                            .filter(s -> s != null && !s.isBlank())
                            .collect(Collectors.joining(","));
            supporter.setSns(snsCombined);
        }

        supporter.setPartnerType(PartnerType.valueOf(request.getPartnerType().toUpperCase()));

        if (request.getAvailableSchedules() != null) {
            supporter.getSchedules().clear();

            Set<SupporterSchedule> newSchedules =
                    request.getAvailableSchedules().stream()
                            .map(
                                    sDto ->
                                            SupporterSchedule.builder()
                                                    .supporter(supporter)
                                                    .day(sDto.getDay())
                                                    .sessions(String.join(",", sDto.getSessions()))
                                                    .startTime(LocalTime.parse(sDto.getStartTime()))
                                                    .endTime(LocalTime.parse(sDto.getEndTime()))
                                                    .build())
                            .collect(Collectors.toSet());

            supporter.getSchedules().addAll(newSchedules);
        }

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

        if (request.getCertifications() != null) {
            Set<SupporterCertification> certifications =
                    request.getCertifications().stream()
                            .map(
                                    c ->
                                            SupporterCertification.builder()
                                                    .type(c.getType())
                                                    .name(c.getName())
                                                    .score(c.getScore())
                                                    .date(c.getDate())
                                                    .issuer(c.getIssuer())
                                                    .certNo(c.getCertNo())
                                                    .build())
                            .collect(Collectors.toSet());
            supporter.getCertifications().clear();
            supporter.getCertifications().addAll(certifications);
        }

        if (request.getAdditionalOptions() != null) {
            supporter.getAdditionalOptions().clear();

            List<SupporterOption> newOptions =
                    request.getAdditionalOptions().stream()
                            .map(
                                    optDto ->
                                            SupporterOption.builder()
                                                    .supporter(supporter)
                                                    .name(optDto.getName())
                                                    .price(optDto.getPrice())
                                                    .build())
                            .collect(Collectors.toList());

            supporter.getAdditionalOptions().addAll(newOptions);
        }

        if (request.getStatus() == Status.SUSPENDED) {
            supporter.setStatus(Status.SUSPENDED);
        } else if (request.getStatus() == Status.APPROVED) {
            supporter.setStatus(Status.APPROVED);
        }

        if (isMajorInfoChanged) {
            if (supporter.getStatus() != Status.SUSPENDED) {
                supporter.setStatus(Status.PENDING);
                supporter.setAdminComment("중요 정보(요금/자격증 등) 수정으로 인한 재심사 진행 중");
            }
        }

        if (supporter.getStatus() == Status.SUSPENDED || supporter.getStatus() == Status.PENDING) {
            integratedSearchRepository.deleteByDomainTypeAndDomainId(
                    "SUPPORTER", supporter.getId());
        } else if (supporter.getStatus() == Status.APPROVED) {
            integratedSearchRepository
                    .findByDomainTypeAndDomainId("SUPPORTER", supporter.getId())
                    .ifPresentOrElse(
                            search -> {
                                search.updateFrom(supporter);
                                integratedSearchRepository.save(search);
                            },
                            () ->
                                    integratedSearchRepository.save(
                                            IntegratedSearch.from(supporter)));
        }

        supporterRepository.save(supporter);
    }

    @Transactional
    public List<SupporterResponse.LicenseMasterDto> getLicenseMasterList(String type) {
        return licenseMasterRepository.findAllByTypeOrderByIsMajorDescNameAsc(type).stream()
                .map(
                        m ->
                                SupporterResponse.LicenseMasterDto.builder()
                                        .name(m.getName())
                                        .issuer(m.getIssuer())
                                        .type(m.getType())
                                        .build())
                .collect(Collectors.toList());
    }

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${api.service-key}")
    private String serviceKey;

    @Transactional
    public void syncLicenseMaster() {
        String url =
                "http://openapi.q-net.or.kr/api/service/rest/InquiryListNationalQualifcationSVC/getList?serviceKey="
                        + serviceKey
                        + "&_type=json";

        try {
            QNetApiResult apiResponse = restTemplate.getForObject(url, QNetApiResult.class);

            if (apiResponse != null
                    && apiResponse.getResponse() != null
                    && apiResponse.getResponse().getBody() != null
                    && apiResponse.getResponse().getBody().getItems() != null) {

                List<QNetApiResult.ApiItem> itemList =
                        apiResponse.getResponse().getBody().getItems().getItem();
                int savedCount = 0;

                for (QNetApiResult.ApiItem item : itemList) {
                    if (!licenseMasterRepository.existsByName(item.getJmfldnm())) {
                        LicenseMaster master =
                                LicenseMaster.builder()
                                        .type("LICENSE")
                                        .name(item.getJmfldnm())
                                        .issuer("한국산업인력공단")
                                        .category(item.getObligfldnm())
                                        .isMajor(false)
                                        .build();
                        licenseMasterRepository.save(master);
                        savedCount++;
                    }
                }
            } else {
                System.out.println("API 응답 구조가 예상과 다르거나 데이터가 없습니다.");
            }
        } catch (Exception e) {
            System.err.println("동기화 중 오류 발생: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class QNetApiResult {
        private Response response;

        @Getter
        @Setter
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Response {
            private ApiHeader header;
            private ApiBody body;
        }

        @Getter
        @Setter
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ApiHeader {
            private String resultCode;
            private String resultMsg;
        }

        @Getter
        @Setter
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ApiBody {
            private ApiItems items;
        }

        @Getter
        @Setter
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ApiItems {
            private List<ApiItem> item;
        }

        @Getter
        @Setter
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ApiItem {
            private String jmfldnm;
            private String obligfldnm;
            private String jmcd;
        }
    }

    @Getter
    @Setter
    public static class CertAuthRequest {
        private String userName;
        private String phoneNo;
        private String identity;
        private String telecom;
        private String loginTypeLevel;
    }

    @Getter
    @Setter
    public static class CertFinalRequest {
        private boolean is2Way = true;
        private String simpleAuth = "1";
        private Map<String, Object> twoWayInfo;
    }

    @Value("${codef.client-id}")
    private String codefClientId;

    @Value("${codef.client-secret}")
    private String codefClientSecret;

    private final String CODEF_TOKEN_URL = "https://oauth.codef.io/oauth/token";

    public String getAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String auth = codefClientId + ":" + codefClientSecret;
        String authHeader =
                "Basic "
                        + Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", authHeader);

        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("grant_type", "client_credentials");
        map.add("scope", "read");

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(map, headers);

        Map<String, Object> response =
                restTemplate.postForObject(CODEF_TOKEN_URL, entity, Map.class);
        return (String) response.get("access_token");
    }

    private final String CODEF_API_URL =
            "https://development.codef.io/v1/kr/public/mw/national-technical-certification/info";

    private HttpHeaders createHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        return headers;
    }

    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper =
            new com.fasterxml.jackson.databind.ObjectMapper();

    public Object requestCertAuth(CertAuthRequest authRequest) {
        try {
            String token = getAccessToken();

            Map<String, Object> body = new HashMap<>();
            body.put("organization", "0001");
            body.put("loginType", "5");
            body.put("loginTypeLevel", authRequest.getLoginTypeLevel());
            body.put("userName", authRequest.getUserName());
            body.put("phoneNo", authRequest.getPhoneNo().replaceAll("[^0-9]", ""));
            body.put("identity", authRequest.getIdentity());
            body.put("telecom", authRequest.getTelecom());
            body.put("identityEncYn", "N");

            String jsonBody = objectMapper.writeValueAsString(body);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, createHeaders(token));
            ResponseEntity<String> responseEntity =
                    restTemplate.postForEntity(CODEF_API_URL, entity, String.class);
            String responseBody = responseEntity.getBody();
            String decodedBody = URLDecoder.decode(responseBody, StandardCharsets.UTF_8);
            return objectMapper.readValue(decodedBody, Object.class);

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("JSON 생성 에러: {}", e.getMessage());
            throw new BusinessLogicException(ExceptionCode.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            log.error("상세 에러 로그: ", e);
            throw e;
        }
    }

    public List<Map<String, Object>> confirmCertAuth(CertFinalRequest finalRequest) {
        String token = getAccessToken();

        Map<String, Object> body = new HashMap<>();
        body.put("is2Way", true);
        body.put("simpleAuth", "1");
        body.put("organization", "0001");
        body.put("twoWayInfo", finalRequest.getTwoWayInfo());

        try {
            String jsonBody = objectMapper.writeValueAsString(body);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, createHeaders(token));

            ResponseEntity<String> responseEntity =
                    restTemplate.postForEntity(CODEF_API_URL, entity, String.class);
            String decodedBody =
                    URLDecoder.decode(responseEntity.getBody(), StandardCharsets.UTF_8);

            Map<String, Object> responseMap = objectMapper.readValue(decodedBody, Map.class);

            Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
            List<Map<String, Object>> resultList = new ArrayList<>();
            if (data != null) {
                if (data.get("resLicenseList") instanceof List) {
                    resultList = (List<Map<String, Object>>) data.get("resLicenseList");
                } else if (data.containsKey("resCategory")) {
                    resultList.add(data);
                }
            }
            log.info("==== 2차 인증 최종 리턴 데이터 분석 ====");
            log.info("결과 리스트 크기: {}", resultList.size());
            for (int i = 0; i < resultList.size(); i++) {
                log.info("인덱스 {}: {}", i, resultList.get(i));
            }
            return resultList;

        } catch (Exception e) {
            log.error("2차 인증 결과 조회 중 상세 에러: ", e);
            throw new BusinessLogicException(ExceptionCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional
    public RsData<Void> deleteSupporter(Long supporterId, Long requesterId) {

        User user =
                userRepository
                        .findById(requesterId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.MEMBER_NOT_FOUND));

        Supporter supporter =
                supporterRepository
                        .findById(supporterId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_NOT_FOUND));

        if (!user.isAdmin() && !supporter.getUser().getId().equals(user.getId())) {
            return new RsData<>("403", "삭제 권한이 없습니다.", null);
        }

        integratedSearchRepository.deleteByDomainTypeAndDomainId("SUPPORTER", supporter.getId());

        reservationRepository.deleteBySupporterId(supporter.getId());

        postRepository.deleteByMateId(supporter.getId());

        bookMarkRepository.deleteBySupporterId(supporter.getId());

        if (supporter.getProfileImageUrl() != null) {
            fileStorageService.deleteProfileImage(supporter.getProfileImageUrl());
        }

        User targetUser = supporter.getUser();

        targetUser.setSupporter(null);

        targetUser.getRoles().remove(Role.SUPPORTER);

        userRepository.save(targetUser);

        supporterRepository.delete(supporter);

        return new RsData<>("200", "서포터 정보가 삭제되었습니다.", null);
    }

    @Transactional(readOnly = true)
    public List<SupporterResponse.SitemapDto> getSitemapMateList() {
        return supporterRepository.findSitemapDataByStatus(Status.APPROVED);
    }

    @Transactional
    public void deleteSupporterByAdmin(Long supporterId, String reason) {
        Supporter supporter =
                supporterRepository
                        .findById(supporterId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_NOT_FOUND));

        User author = supporter.getUser();

        if (author != null) {
            notificationService.sendNotification(author, DomainType.MATE, "여행친구 삭제 알림", reason);
            author.setSupporter(null);
            author.getRoles().remove(Role.SUPPORTER);
            userRepository.save(author);
        }

        integratedSearchRepository.deleteByDomainTypeAndDomainId("SUPPORTER", supporterId);
        reservationRepository.deleteBySupporterId(supporterId);
        postRepository.deleteByMateId(supporterId);
        bookMarkRepository.deleteBySupporterId(supporterId);

        if (supporter.getProfileImageUrl() != null) {
            fileStorageService.deleteProfileImage(supporter.getProfileImageUrl());
        }

        supporterRepository.delete(supporter);
        supporterRepository.flush();
    }

    @Transactional
    public void suspendSupporterByAdmin(Long supporterId, String reason) {
        Supporter supporter =
                supporterRepository
                        .findById(supporterId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.SUPPORTER_NOT_FOUND));
        supporter.setStatus(Status.SUSPENDED);
        supporter.setAdminComment(reason);
        integratedSearchRepository.deleteByDomainTypeAndDomainId("SUPPORTER", supporter.getId());
        User author = supporter.getUser();
        if (author != null) {
            notificationService.sendNotification(author, DomainType.MATE, "여행친구 일시정지 알림", reason);
        }
    }

    public List<SupporterResponse> getMainMatesWithRoute(Long userId) {
        List<Supporter> supporters =
                supporterRepository.findMainMatesWithRouteByStatus(Status.APPROVED);

        return supporters.stream()
                .distinct()
                .map(
                        supporter -> {
                            SupporterResponse response =
                                    this.convertToResponseWithFullUrls(supporter);
                            boolean isLiked = false;
                            if (userId != null && supporter.getId() != null) {
                                isLiked =
                                        bookMarkRepository
                                                .existsBySupporterIdAndUserIdAndIsActiveTrue(
                                                        supporter.getId(), userId);
                            }
                            response.setLiked(isLiked);
                            return response;
                        })
                .collect(Collectors.toList());
    }
}
