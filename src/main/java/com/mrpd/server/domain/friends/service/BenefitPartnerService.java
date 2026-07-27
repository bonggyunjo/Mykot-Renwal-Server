package com.mrpd.server.domain.friends.service;

import com.mrpd.server.domain.friends.dto.request.CreateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.request.FriendsEditInformationRequest;
import com.mrpd.server.domain.friends.dto.request.FriendsSearchRequest;
import com.mrpd.server.domain.friends.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.friends.dto.response.CreateBenefitPartnerResponse;
import com.mrpd.server.domain.friends.dto.response.MyFriendsResponse;
import com.mrpd.server.domain.friends.entity.*;
import com.mrpd.server.domain.friends.mapper.BenefitPartnerMapper;
import com.mrpd.server.domain.friends.repository.BenefitPartnerRepository;
import com.mrpd.server.domain.friends.repository.FriendsEditInformationRepository;
import com.mrpd.server.domain.friends.repository.FriendsImageRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.notification.service.NotificationService;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.search.entity.IntegratedSearch;
import com.mrpd.server.domain.search.repository.IntegratedSearchRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.notification.DomainType;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 베네핏 파트너(BenefitPartner) 관련 비즈니스 로직을 처리하는 서비스 클래스 베네핏 파트너 정보의 생성, 조회, 수정, 삭제 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BenefitPartnerService {

    private final BenefitPartnerRepository benefitPartnerRepository;
    private final UserService userService;
    private final BenefitPartnerMapper benefitPartnerMapper;
    private final FileStorageService fileStorageService;
    private final PostService postService;
    private final FriendsImageRepository friendsImageRepository;
    private final FriendsEditInformationRepository friendsEditInformationRepository;
    private final PostRepository postRepository;
    private final IntegratedSearchRepository integratedSearchRepository;
    private final NotificationService notificationService;

    /**
     * 새로운 베네핏 파트너 정보를 생성합니다. 현재 로그인한 사용자가 베네핏 파트너를 등록합니다.
     *
     * @param request 베네핏 파트너 정보 생성 요청 데이터 (상호명, 대표자명, 카테고리, 주소 등)
     * @param userId 베네핏 파트너 정보를 등록할 사용자의 ID
     * @return 생성된 베네핏 파트너 정보 응답 데이터 (201 상태 코드)
     * @throws BusinessLogicException 사용자를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<CreateBenefitPartnerResponse> createBenefitPartner(
            CreateBenefitPartnerRequest request,
            MultipartFile mainImage,
            List<MultipartFile> menuImages,
            List<MultipartFile> detailImages,
            List<MultipartFile> licenseImages,
            Long userId) {

        BenefitPartner benefitPartner = benefitPartnerMapper.toEntity(request);
        if (request.getStatus() != null) {
            benefitPartner.setStatus(Status.valueOf(request.getStatus().toUpperCase()));
        } else {
            benefitPartner.setStatus(Status.PENDING);
        }
        benefitPartner.updateSearchName();
        benefitPartner.setUser(userService.findById(userId));
        benefitPartner.setBusinessNumber(request.getBusinessNumber());
        benefitPartner.setLatitude(request.getLatitude());
        benefitPartner.setLongitude(request.getLongitude());
        benefitPartner.setRoadAddressKr(request.getRoadAddress());

        if (mainImage != null && !mainImage.isEmpty()) {
            String mainPhotoPath =
                    fileStorageService.saveFriendsImage(
                            mainImage, request.getBusinessName(), "대표이미지");
            benefitPartner.setPhoto(mainPhotoPath);
        }

        if (request.getBusinessNumber() != null && !request.getBusinessNumber().isBlank()) {
            if (licenseImages != null
                    && !licenseImages.isEmpty()
                    && !licenseImages.get(0).isEmpty()) {
                List<String> licensePaths =
                        fileStorageService.saveFriendsImages(
                                licenseImages, request.getBusinessName());

                for (String path : licensePaths) {
                    FriendsLicenseImage licenseImage =
                            FriendsLicenseImage.builder()
                                    .imagePath(path)
                                    .benefitPartner(benefitPartner)
                                    .build();
                    benefitPartner.addLicenseImage(licenseImage);
                }
            }
        }

        if (request.getMenus() != null) {
            int imageIdx = 0;
            for (int i = 0; i < request.getMenus().size(); i++) {
                var menuRequest = request.getMenus().get(i);
                var menuEntity = benefitPartner.getMenus().get(i);
                menuEntity.updateSearchName();
                menuEntity.setHalal(menuRequest.isHalal());
                menuEntity.setVegan(menuRequest.isVegan());
                menuEntity.setSpicyLevel(menuRequest.getSpicyLevel());

                if (menuRequest.isHasNewPhoto()
                        && menuImages != null
                        && imageIdx < menuImages.size()) {
                    String menuPath =
                            fileStorageService.saveFriendsImage(
                                    menuImages.get(imageIdx++),
                                    request.getBusinessName(),
                                    menuRequest.getMenuName());
                    menuEntity.setMenuPhoto(menuPath);
                }
            }
        }

        if (detailImages != null && !detailImages.isEmpty()) {
            List<String> detailPaths =
                    fileStorageService.saveFriendsImages(detailImages, request.getBusinessName());

            for (String path : detailPaths) {
                FriendsImage friendsImage =
                        FriendsImage.builder()
                                .imagePath(path)
                                .benefitPartner(benefitPartner)
                                .build();
                benefitPartner.addImage(friendsImage);
            }
        }

        if (benefitPartner.getMenus() != null) {
            benefitPartner.getMenus().forEach(menu -> menu.setBenefitPartner(benefitPartner));
        }

        if (request.getBusinessHours() != null && !request.getBusinessHours().isEmpty()) {
            for (var bhRequest : request.getBusinessHours()) {
                FriendsBusinessHour businessHourEntity =
                        FriendsBusinessHour.builder()
                                .dayOfWeek(bhRequest.getDayOfWeek())
                                .openTime(bhRequest.getOpenTime())
                                .closeTime(bhRequest.getCloseTime())
                                .isClosed(bhRequest.isClosed())
                                .benefitPartner(benefitPartner)
                                .build();

                benefitPartner.getBusinessHourList().add(businessHourEntity);
            }
        }

        BenefitPartner saved = benefitPartnerRepository.save(benefitPartner);
        CreateBenefitPartnerResponse response =
                benefitPartnerMapper.toCreateBenefitPartnerDto(saved);

        List<CreateBenefitPartnerResponse.LicenseImageResponse> licenseResponses =
                saved.getLicenseImages().stream()
                        .map(
                                img ->
                                        CreateBenefitPartnerResponse.LicenseImageResponse.builder()
                                                .id(img.getId())
                                                .imagePath(
                                                        fileStorageService.getFriendsImageUrl(
                                                                img.getImagePath()))
                                                .build())
                        .collect(Collectors.toList());

        response.setLicenseImages(licenseResponses);
        if (saved.getStatus() == Status.PENDING) {
            notificationService.sendNotificationToAdmins(
                    DomainType.STORE,
                    "새로운 매장 등록 신청",
                    saved.getBusinessName() + " 매장의 등록 신청이 접수되었습니다.");
        }
        String returnMsg =
                saved.getStatus() == Status.DRAFT ? "임시저장 되었습니다." : "마이콧 프렌즈 정보가 등록되었습니다.";
        return new RsData<>("201", returnMsg, response);
    }

    /**
     * 승인된 모든 베네핏 파트너 정보를 조회합니다. Status가 APPROVED인 베네핏 파트너만 조회됩니다.
     *
     * @return 승인된 베네핏 파트너 상세 정보 리스트
     */
    @Transactional
    public RsData<List<BenefitPartnerDetailResponse>> getAllBenefitPartners(String categoryStr) {
        List<BenefitPartner> benefitPartners;

        if (categoryStr != null && !categoryStr.isBlank()) {
            PartnerCategory category = PartnerCategory.valueOf(categoryStr.toUpperCase());
            benefitPartners =
                    benefitPartnerRepository.findAllByStatusAndCategory(Status.APPROVED, category);
        } else {
            benefitPartners = benefitPartnerRepository.findAllByStatus(Status.APPROVED);
        }

        List<BenefitPartnerDetailResponse> response =
                benefitPartners.stream()
                        .map(
                                partner -> {
                                    BenefitPartnerDetailResponse dto =
                                            benefitPartnerMapper.toDetailDto(partner);
                                    double avgRating =
                                            postService.getAverageRating(partner.getId());
                                    dto.setRating(avgRating);
                                    dto.setPhoto(
                                            fileStorageService.getFriendsImageUrl(
                                                    partner.getPhoto()));
                                    return dto;
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "베네핏 파트너 목록을 조회했습니다.", response);
    }

    /**
     * 특정 베네핏 파트너의 상세 정보를 조회합니다. Status에 상관없이 모든 상태의 베네핏 파트너를 조회할 수 있습니다.
     *
     * @param partnerId 베네핏 파트너 ID
     * @return 베네핏 파트너 상세 정보 응답 데이터
     * @throws BusinessLogicException 베네핏 파트너를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<BenefitPartnerDetailResponse> getBenefitPartnerDetail(Long partnerId) {
        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        BenefitPartnerDetailResponse response = benefitPartnerMapper.toDetailDto(benefitPartner);
        response.setOfficial(benefitPartner.isOfficial());
        response.setRoadAddressKr(benefitPartner.getRoadAddressKr());

        if (benefitPartner.getUser() != null) {
            response.setUserId(benefitPartner.getUser().getId());
        } else {
            response.setUserId(null);
        }

        if (response.getImages() != null) {
            response.getImages()
                    .forEach(
                            img ->
                                    img.setImagePath(
                                            fileStorageService.getFriendsImageUrl(
                                                    img.getImagePath())));
        }

        if (benefitPartner.getImages() != null && !benefitPartner.getImages().isEmpty()) {
            List<BenefitPartnerDetailResponse.FriendsImageResponse> images =
                    benefitPartner.getImages().stream()
                            .map(
                                    img -> {
                                        BenefitPartnerDetailResponse.FriendsImageResponse imageDto =
                                                new BenefitPartnerDetailResponse
                                                        .FriendsImageResponse();
                                        imageDto.setId(img.getId());
                                        imageDto.setImagePath(
                                                fileStorageService.getFriendsImageUrl(
                                                        img.getImagePath()));
                                        return imageDto;
                                    })
                            .collect(Collectors.toList());
            response.setImages(images);
        }

        response.setPhoto(fileStorageService.getFriendsImageUrl(benefitPartner.getPhoto()));

        double avgRating = postService.getAverageRating(partnerId);
        response.setRating(avgRating);

        if (response.getMenus() != null && !benefitPartner.getMenus().isEmpty()) {
            for (int i = 0; i < benefitPartner.getMenus().size(); i++) {
                String menuPhotoPath = benefitPartner.getMenus().get(i).getMenuPhoto();
                if (i < response.getMenus().size()) {
                    response.getMenus()
                            .get(i)
                            .setPhoto(fileStorageService.getFriendsImageUrl(menuPhotoPath));
                }
            }
        }

        List<Post> allReviews = postRepository.findAllByFriendsId(partnerId);

        Map<String, Long> counts =
                allReviews.stream()
                        .filter(p -> p.getSelectedKeywords() != null)
                        .flatMap(p -> p.getSelectedKeywords().stream())
                        .collect(Collectors.groupingBy(k -> k, Collectors.counting()));

        List<BenefitPartnerDetailResponse.KeywordStatResponse> stats =
                counts.entrySet().stream()
                        .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                        .map(
                                entry ->
                                        new BenefitPartnerDetailResponse.KeywordStatResponse(
                                                entry.getKey(), entry.getValue().intValue()))
                        .collect(Collectors.toList());

        response.setKeywordStats(stats);

        return new RsData<>("200", "베네핏 파트너 정보를 조회했습니다.", response);
    }

    /**
     * 특정 베네핏 파트너 정보를 수정합니다. 작성자만 수정할 수 있으며, 작성자가 아닌 경우 403 Forbidden 오류가 발생합니다. Status에 상관없이 모든 상태의
     * 베네핏 파트너를 수정할 수 있습니다.
     *
     * @param partnerId 수정할 베네핏 파트너의 ID
     * @param request 베네핏 파트너 정보 수정 요청 데이터
     * @param userId 현재 인증된 사용자 ID (작성자 확인용)
     * @return 수정된 베네핏 파트너 상세 정보 응답 데이터
     * @throws BusinessLogicException 베네핏 파트너를 찾을 수 없거나, 작성자가 아닌 경우
     */
    @Transactional
    public RsData<BenefitPartnerDetailResponse> updateBenefitPartner(
            Long partnerId,
            UpdateBenefitPartnerRequest request,
            MultipartFile mainImage,
            List<MultipartFile> detailImages,
            List<MultipartFile> menuImages,
            List<MultipartFile> licenseImages,
            Long userId) {

        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        User currentUser = userService.findById(userId);
        boolean isAdmin =
                currentUser.getRoles().stream()
                        .anyMatch(
                                role -> {
                                    String roleStr = String.valueOf(role).toUpperCase().trim();
                                    return roleStr.equals("ADMIN") || roleStr.equals("ROLE_ADMIN");
                                });

        if (!isAdmin) {
            if (benefitPartner.getUser() == null
                    || !benefitPartner.getUser().getId().equals(userId)) {
                throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
            }
        }

        String oldPhotoPath = benefitPartner.getPhoto();

        if (mainImage != null && !mainImage.isEmpty()) {
            if (oldPhotoPath != null) {
                saveAsDetailImage(benefitPartner, oldPhotoPath);
            }

            String newPath =
                    fileStorageService.saveFriendsImage(
                            mainImage, request.getBusinessName(), "main");
            benefitPartner.setPhoto(newPath);
        } else if (request.getPhoto() != null) {
            String photoUrl = request.getPhoto();
            if (photoUrl.startsWith("//")) {
                benefitPartner.setPhoto("https:" + photoUrl);
            } else if (photoUrl.contains("images/")) {
                String relativePath = photoUrl.substring(photoUrl.indexOf("images/") + 7);
                benefitPartner.setPhoto(relativePath);
            } else {
                benefitPartner.setPhoto(photoUrl);
            }
        }

        if (detailImages != null && !detailImages.isEmpty()) {
            for (MultipartFile file : detailImages) {
                String path =
                        fileStorageService.saveFriendsImage(
                                file, request.getBusinessName(), "상세이미지");
                FriendsImage friendsImage =
                        FriendsImage.builder()
                                .imagePath(path)
                                .benefitPartner(benefitPartner)
                                .build();
                benefitPartner.getImages().add(friendsImage);
            }
        }

        if (request.getDeletedPhotoIds() != null && !request.getDeletedPhotoIds().isEmpty()) {
            for (Long photoId : request.getDeletedPhotoIds()) {
                FriendsImage image =
                        friendsImageRepository
                                .findById(photoId)
                                .orElseThrow(() -> new EntityNotFoundException("이미지를 찾을 수 없습니다."));
                fileStorageService.deleteImage(image.getImagePath());
                benefitPartner.getImages().remove(image);
                friendsImageRepository.delete(image);
            }
        }

        if (licenseImages != null && !licenseImages.isEmpty()) {
            List<String> licensePaths =
                    fileStorageService.saveFriendsImages(licenseImages, request.getBusinessName());
            for (String path : licensePaths) {
                FriendsLicenseImage newLicense =
                        FriendsLicenseImage.builder()
                                .imagePath(path)
                                .benefitPartner(benefitPartner)
                                .build();
                benefitPartner.addLicenseImage(newLicense);
            }
        }

        if (request.getDeletedLicenseIds() != null && !request.getDeletedLicenseIds().isEmpty()) {
            benefitPartner
                    .getLicenseImages()
                    .removeIf(
                            img -> {
                                if (request.getDeletedLicenseIds().contains(img.getId())) {
                                    fileStorageService.deleteImage(img.getImagePath());
                                    return true;
                                }
                                return false;
                            });
        }

        List<PartnerMenu> existingMenus = benefitPartner.getMenus();
        List<UpdateBenefitPartnerRequest.MenuRequest> menuRequests = request.getMenus();

        List<Long> requestMenuIds =
                menuRequests.stream()
                        .map(UpdateBenefitPartnerRequest.MenuRequest::getMenuId)
                        .filter(id -> id != null)
                        .toList();
        existingMenus.removeIf(menu -> !requestMenuIds.contains(menu.getId()));

        final int[] imageIdx = {0};
        for (UpdateBenefitPartnerRequest.MenuRequest menuDto : menuRequests) {
            if (menuDto.getMenuId() != null) {
                existingMenus.stream()
                        .filter(m -> m.getId().equals(menuDto.getMenuId()))
                        .findFirst()
                        .ifPresent(
                                menu -> {
                                    menu.setMenuName(menuDto.getMenuName());
                                    menu.updateSearchName();
                                    menu.setPrice(menuDto.getPrice());
                                    menu.setMenuDescription(menuDto.getMenuDescription());
                                    menu.setHalal(menuDto.isHalal());
                                    menu.setVegan(menuDto.isVegan());
                                    menu.setSpicyLevel(menuDto.getSpicyLevel());
                                    menu.setMain(menuDto.isMain());
                                    menu.setMainService(menuDto.isMainService());

                                    if (menuDto.isPhotoDeleted()) {
                                        fileStorageService.deleteImage(menu.getMenuPhoto());
                                        menu.setMenuPhoto(null);
                                    }

                                    if (menuDto.isHasNewPhoto()
                                            && menuImages != null
                                            && imageIdx[0] < menuImages.size()) {
                                        if (menu.getMenuPhoto() != null) {
                                            fileStorageService.deleteImage(menu.getMenuPhoto());
                                        }
                                        String path =
                                                fileStorageService.saveFriendsImage(
                                                        menuImages.get(imageIdx[0]++),
                                                        request.getBusinessName(),
                                                        menuDto.getMenuName());
                                        menu.setMenuPhoto(path);
                                    }
                                });
            } else {
                PartnerMenu newMenu = new PartnerMenu();
                newMenu.setMenuName(menuDto.getMenuName());
                newMenu.updateSearchName();
                newMenu.setPrice(menuDto.getPrice());
                newMenu.setMenuDescription(menuDto.getMenuDescription());
                newMenu.setHalal(menuDto.isHalal());
                newMenu.setVegan(menuDto.isVegan());
                newMenu.setSpicyLevel(menuDto.getSpicyLevel());
                newMenu.setMain(menuDto.isMain());
                newMenu.setMainService(menuDto.isMainService());

                if (menuDto.isHasNewPhoto()
                        && menuImages != null
                        && imageIdx[0] < menuImages.size()) {
                    String path =
                            fileStorageService.saveFriendsImage(
                                    menuImages.get(imageIdx[0]++),
                                    request.getBusinessName(),
                                    menuDto.getMenuName());
                    newMenu.setMenuPhoto(path);
                }
                newMenu.setBenefitPartner(benefitPartner);
                if (benefitPartner.getMenus() == null) {
                    benefitPartner.setMenus(new ArrayList<>());
                }
                benefitPartner.getMenus().add(newMenu);
            }
        }

        benefitPartnerMapper.updateEntity(request, benefitPartner);
        benefitPartner.updateSearchName();
        benefitPartner.setBusinessNumber(request.getBusinessNumber());
        benefitPartner.setLatitude(request.getLatitude());
        benefitPartner.setLongitude(request.getLongitude());
        benefitPartner.setRoadAddressKr(request.getRoadAddress());

        BenefitPartner saved = benefitPartnerRepository.save(benefitPartner);
        BenefitPartnerDetailResponse response = benefitPartnerMapper.toDetailDto(saved);

        response.setPhoto(fileStorageService.getFriendsImageUrl(saved.getPhoto()));

        if (response.getMenus() != null) {
            for (int i = 0; i < saved.getMenus().size(); i++) {
                String menuPhotoPath = saved.getMenus().get(i).getMenuPhoto();
                if (menuPhotoPath != null && !menuPhotoPath.isEmpty()) {
                    response.getMenus()
                            .get(i)
                            .setPhoto(fileStorageService.getFriendsImageUrl(menuPhotoPath));
                } else {
                    response.getMenus().get(i).setPhoto(null);
                }
            }
        }

        if (request.getBusinessHours() != null) {
            benefitPartner.getBusinessHourList().clear();
            for (var bhRequest : request.getBusinessHours()) {
                FriendsBusinessHour businessHourEntity =
                        FriendsBusinessHour.builder()
                                .dayOfWeek(bhRequest.getDayOfWeek())
                                .openTime(bhRequest.getOpenTime())
                                .closeTime(bhRequest.getCloseTime())
                                .isClosed(bhRequest.isClosed())
                                .benefitPartner(benefitPartner)
                                .build();

                benefitPartner.getBusinessHourList().add(businessHourEntity);
            }
        }

        if (saved.getUser() != null) {
            response.setUserId(saved.getUser().getId());
        } else {
            response.setUserId(null);
        }

        if (saved.getStatus() == Status.APPROVED) {
            integratedSearchRepository
                    .findByDomainTypeAndDomainId("FRIENDS", saved.getId())
                    .ifPresentOrElse(
                            search -> {
                                search.updateFrom(saved);
                                integratedSearchRepository.save(search);
                            },
                            () -> integratedSearchRepository.save(IntegratedSearch.from(saved)));
        }

        return new RsData<>("200", "정보가 성공적으로 수정되었습니다.", response);
    }

    private void saveAsDetailImage(BenefitPartner partner, String path) {
        boolean exists =
                partner.getImages().stream().anyMatch(img -> img.getImagePath().equals(path));

        if (!exists) {
            FriendsImage backupImg =
                    FriendsImage.builder().imagePath(path).benefitPartner(partner).build();
            partner.getImages().add(backupImg);
        }
    }

    /**
     * 베네핏 파트너의 상태를 변경합니다.
     *
     * @param partnerId 상태를 변경할 베네핏 파트너의 ID
     * @param status 변경할 새로운 상태
     * @return 상태 변경된 베네핏 파트너 정보 응답 데이터
     * @throws BusinessLogicException 베네핏 파트너를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<BenefitPartnerDetailResponse> changeStatus(
            Long partnerId, Status status, String reason, String category) {
        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        benefitPartner.setStatus(status);

        if (category != null && !category.isEmpty()) {
            try {
                PartnerCategory partnerCategory = PartnerCategory.valueOf(category);
                benefitPartner.setCategory(partnerCategory);
            } catch (IllegalArgumentException e) {
                log.error("잘못된 카테고리 값: {}", category);
                throw new BusinessLogicException(ExceptionCode.CATEGORY_NOT_FOUND);
            }
        }

        if (status == Status.REJECTED) {
            benefitPartner.setRejectionReason(reason);
        } else if (status == Status.APPROVED) {
            benefitPartner.setRejectionReason(null);
        }

        if (status == Status.APPROVED) {
            integratedSearchRepository
                    .findByDomainTypeAndDomainId("FRIENDS", partnerId)
                    .ifPresentOrElse(
                            search -> {
                                search.updateFrom(benefitPartner);
                                integratedSearchRepository.save(search);
                            },
                            () ->
                                    integratedSearchRepository.save(
                                            IntegratedSearch.from(benefitPartner)));
        } else {
            integratedSearchRepository.deleteByDomainTypeAndDomainId("FRIENDS", partnerId);
        }

        BenefitPartnerDetailResponse response = benefitPartnerMapper.toDetailDto(benefitPartner);

        return new RsData<>("200", "프렌즈 상태가 변경되었습니다.", response);
    }

    /**
     * 관리자 전용: 베네핏 파트너 정보를 수정합니다. 작성자 체크 없이 수정 가능합니다.
     *
     * @param partnerId 수정할 베네핏 파트너의 ID
     * @param request 베네핏 파트너 정보 수정 요청 데이터
     * @return 수정된 베네핏 파트너 상세 정보 응답 데이터
     * @throws BusinessLogicException 베네핏 파트너를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<BenefitPartnerDetailResponse> updateBenefitPartnerByAdmin(
            Long partnerId,
            UpdateBenefitPartnerRequest request,
            MultipartFile mainImage,
            List<MultipartFile> detailImages,
            List<MultipartFile> menuImages) {
        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        benefitPartnerMapper.updateEntity(request, benefitPartner);
        benefitPartner.updateSearchName();
        benefitPartner.setBusinessNumber(request.getBusinessNumber());
        benefitPartner.setLatitude(request.getLatitude());
        benefitPartner.setLongitude(request.getLongitude());
        benefitPartner.setRoadAddressKr(request.getRoadAddress());

        String oldPhotoPath = benefitPartner.getPhoto();
        if (mainImage != null && !mainImage.isEmpty()) {
            if (oldPhotoPath != null) {
                saveAsDetailImage(benefitPartner, oldPhotoPath);
            }

            String newPath =
                    fileStorageService.saveFriendsImage(
                            mainImage, request.getBusinessName(), "main");
            benefitPartner.setPhoto(newPath);
        } else if (request.getPhoto() != null) {
            String photoUrl = request.getPhoto();
            if (photoUrl.startsWith("//")) {
                benefitPartner.setPhoto("https:" + photoUrl);
            } else if (photoUrl.contains("images/")) {
                String relativePath = photoUrl.substring(photoUrl.indexOf("images/") + 7);
                benefitPartner.setPhoto(relativePath);
            } else {
                benefitPartner.setPhoto(photoUrl);
            }
        }

        if (detailImages != null && !detailImages.isEmpty()) {
            for (MultipartFile file : detailImages) {
                String path =
                        fileStorageService.saveFriendsImage(
                                file, request.getBusinessName(), "상세이미지");
                FriendsImage friendsImage =
                        FriendsImage.builder()
                                .imagePath(path)
                                .benefitPartner(benefitPartner)
                                .build();
                benefitPartner.getImages().add(friendsImage);
            }
        }

        if (request.getDeletedPhotoIds() != null && !request.getDeletedPhotoIds().isEmpty()) {
            for (Long photoId : request.getDeletedPhotoIds()) {
                FriendsImage image =
                        friendsImageRepository
                                .findById(photoId)
                                .orElseThrow(() -> new EntityNotFoundException("이미지를 찾을 수 없습니다."));
                fileStorageService.deleteImage(image.getImagePath());
                benefitPartner.getImages().remove(image);
                friendsImageRepository.delete(image);
            }
        }

        List<PartnerMenu> existingMenus = benefitPartner.getMenus();
        List<UpdateBenefitPartnerRequest.MenuRequest> menuRequests = request.getMenus();

        if (menuRequests != null) {
            List<Long> requestMenuIds =
                    menuRequests.stream()
                            .map(UpdateBenefitPartnerRequest.MenuRequest::getMenuId)
                            .filter(id -> id != null)
                            .toList();
            existingMenus.removeIf(menu -> !requestMenuIds.contains(menu.getId()));

            final int[] imageIdx = {0};
            for (UpdateBenefitPartnerRequest.MenuRequest menuDto : menuRequests) {
                if (menuDto.getMenuId() != null) {
                    existingMenus.stream()
                            .filter(m -> m.getId().equals(menuDto.getMenuId()))
                            .findFirst()
                            .ifPresent(
                                    menu -> {
                                        menu.setMenuName(menuDto.getMenuName());
                                        menu.updateSearchName();
                                        menu.setPrice(menuDto.getPrice());
                                        menu.setMenuDescription(menuDto.getMenuDescription());
                                        menu.setHalal(menuDto.isHalal());
                                        menu.setVegan(menuDto.isVegan());
                                        menu.setSpicyLevel(menuDto.getSpicyLevel());
                                        menu.setMain(menuDto.isMain());
                                        menu.setMainService(menuDto.isMainService());

                                        if (menuDto.isPhotoDeleted()) {
                                            fileStorageService.deleteImage(menu.getMenuPhoto());
                                            menu.setMenuPhoto(null);
                                        }

                                        if (menuDto.isHasNewPhoto()
                                                && menuImages != null
                                                && imageIdx[0] < menuImages.size()) {
                                            if (menu.getMenuPhoto() != null) {
                                                fileStorageService.deleteImage(menu.getMenuPhoto());
                                            }
                                            String path =
                                                    fileStorageService.saveFriendsImage(
                                                            menuImages.get(imageIdx[0]++),
                                                            request.getBusinessName(),
                                                            menuDto.getMenuName());
                                            menu.setMenuPhoto(path);
                                        }
                                    });
                } else {
                    PartnerMenu newMenu = new PartnerMenu();
                    newMenu.setMenuName(menuDto.getMenuName());
                    newMenu.updateSearchName();
                    newMenu.setPrice(menuDto.getPrice());
                    newMenu.setMenuDescription(menuDto.getMenuDescription());
                    newMenu.setHalal(menuDto.isHalal());
                    newMenu.setVegan(menuDto.isVegan());
                    newMenu.setSpicyLevel(menuDto.getSpicyLevel());
                    newMenu.setMain(menuDto.isMain());
                    newMenu.setMainService(menuDto.isMainService());

                    if (menuDto.isHasNewPhoto()
                            && menuImages != null
                            && imageIdx[0] < menuImages.size()) {
                        String path =
                                fileStorageService.saveFriendsImage(
                                        menuImages.get(imageIdx[0]++),
                                        request.getBusinessName(),
                                        menuDto.getMenuName());
                        newMenu.setMenuPhoto(path);
                    }
                    newMenu.setBenefitPartner(benefitPartner);
                    if (benefitPartner.getMenus() == null) {
                        benefitPartner.setMenus(new ArrayList<>());
                    }
                    benefitPartner.getMenus().add(newMenu);
                }
            }
        }

        if (request.getBusinessHours() != null) {
            benefitPartner.getBusinessHourList().clear();
            for (var bhRequest : request.getBusinessHours()) {
                FriendsBusinessHour businessHourEntity =
                        FriendsBusinessHour.builder()
                                .dayOfWeek(bhRequest.getDayOfWeek())
                                .openTime(bhRequest.getOpenTime())
                                .closeTime(bhRequest.getCloseTime())
                                .isClosed(bhRequest.isClosed())
                                .benefitPartner(benefitPartner)
                                .build();

                benefitPartner.getBusinessHourList().add(businessHourEntity);
            }
        }

        BenefitPartner saved = benefitPartnerRepository.save(benefitPartner);

        if (saved.getStatus() == Status.APPROVED) {
            integratedSearchRepository
                    .findByDomainTypeAndDomainId("FRIENDS", saved.getId())
                    .ifPresentOrElse(
                            search -> {
                                search.updateFrom(saved);
                                integratedSearchRepository.save(search);
                            },
                            () -> integratedSearchRepository.save(IntegratedSearch.from(saved)));
        }

        BenefitPartnerDetailResponse response = benefitPartnerMapper.toDetailDto(saved);

        response.setPhoto(fileStorageService.getFriendsImageUrl(saved.getPhoto()));

        if (response.getMenus() != null) {
            for (int i = 0; i < saved.getMenus().size(); i++) {
                String menuPhotoPath = saved.getMenus().get(i).getMenuPhoto();
                if (menuPhotoPath != null && !menuPhotoPath.isEmpty()) {
                    response.getMenus()
                            .get(i)
                            .setPhoto(fileStorageService.getFriendsImageUrl(menuPhotoPath));
                } else {
                    response.getMenus().get(i).setPhoto(null);
                }
            }
        }

        if (saved.getStatus() == Status.APPROVED) {
            integratedSearchRepository
                    .findByDomainTypeAndDomainId("FRIENDS", saved.getId())
                    .ifPresentOrElse(
                            search -> {
                                search.updateFrom(saved);
                                integratedSearchRepository.save(search);
                            },
                            () -> integratedSearchRepository.save(IntegratedSearch.from(saved)));
        }

        return new RsData<>("200", "베네핏 파트너 정보가 수정되었습니다.", response);
    }

    /**
     * 베네핏 파트너 정보를 삭제합니다. 작성자만 삭제 가능합니다.
     *
     * @param partnerId 삭제할 베네핏 파트너 ID
     * @param userId 현재 로그인한 사용자 ID
     * @return 삭제 성공 응답
     * @throws BusinessLogicException 베네핏 파트너를 찾을 수 없거나 작성자가 아닌 경우
     */
    @Transactional
    public RsData<?> deleteBenefitPartner(Long partnerId, Long userId) {
        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        if (!benefitPartner.getUser().getId().equals(userId)) {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }

        cleanupRelatedPosts(partnerId);

        deleteAllPhysicalFiles(benefitPartner);
        integratedSearchRepository.deleteByDomainTypeAndDomainId("FRIENDS", partnerId);

        benefitPartnerRepository.delete(benefitPartner);
        return new RsData<>("200", "정보가 삭제되었습니다.", null);
    }

    /**
     * 관리자 전용: 베네핏 파트너 정보를 삭제합니다. 작성자 체크 없이 삭제 가능합니다.
     *
     * @param partnerId 삭제할 베네핏 파트너의 ID
     * @return 삭제 성공 응답
     * @throws BusinessLogicException 베네핏 파트너를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<?> deleteBenefitPartnerByAdmin(Long partnerId) {
        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        cleanupRelatedPosts(partnerId);

        deleteAllPhysicalFiles(benefitPartner);
        integratedSearchRepository.deleteByDomainTypeAndDomainId("FRIENDS", partnerId);

        benefitPartnerRepository.delete(benefitPartner);

        return new RsData<>("200", "프렌즈 정보가 삭제되었습니다.", null);
    }

    private void cleanupRelatedPosts(Long partnerId) {
        List<Post> privateReviews = postRepository.findAllByFriendsIdAndIsSharedFalse(partnerId);
        deletePostsWithFiles(privateReviews);

        postRepository.anonymizeBenefitPartnerReviews(partnerId);
    }

    private void deletePostsWithFiles(List<Post> posts) {
        if (posts == null || posts.isEmpty()) return;

        for (Post post : posts) {
            if (post.getImagePaths() != null && !post.getImagePaths().isEmpty()) {
                fileStorageService.deleteImages(post.getImagePaths());
            }
            if (post.getVideoPaths() != null && !post.getVideoPaths().isEmpty()) {
                fileStorageService.deleteVideos(post.getVideoPaths());
            }
            postRepository.delete(post);
        }
    }

    /**
     * 관리자 전용: 모든 상태의 베네핏 파트너 정보를 조회합니다. Status에 상관없이 모든 베네핏 파트너를 조회합니다.
     *
     * @return 모든 상태의 베네핏 파트너 상세 정보 리스트
     */
    @Transactional
    public RsData<List<BenefitPartnerDetailResponse>> getAllBenefitPartnersByAdmin(Status status) {
        List<BenefitPartner> benefitPartners = benefitPartnerRepository.findAll();

        if (status != null) {
            benefitPartners = benefitPartnerRepository.findByStatus(status);
        } else {
            benefitPartners = benefitPartnerRepository.findAll();
        }

        List<BenefitPartnerDetailResponse> response =
                benefitPartners.stream()
                        .map(
                                partner -> {
                                    BenefitPartnerDetailResponse dto =
                                            benefitPartnerMapper.toDetailDto(partner);

                                    return convertPathsToUrls(dto);
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "베네핏 파트너 목록을 조회했습니다.", response);
    }

    private BenefitPartnerDetailResponse convertPathsToUrls(BenefitPartnerDetailResponse dto) {
        if (dto.getPhoto() != null) {
            dto.setPhoto(fileStorageService.getFriendsImageUrl(dto.getPhoto()));
        }

        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            dto.getImages()
                    .forEach(
                            img -> {
                                if (img.getImagePath() != null) {
                                    img.setImagePath(
                                            fileStorageService.getFriendsImageUrl(
                                                    img.getImagePath()));
                                }
                            });
        }

        if (dto.getMenus() != null && !dto.getMenus().isEmpty()) {
            dto.getMenus()
                    .forEach(
                            menu -> {
                                if (menu.getPhoto() != null) {
                                    menu.setPhoto(
                                            fileStorageService.getFriendsImageUrl(menu.getPhoto()));
                                }
                            });
        }

        if (dto.getLicenseImages() != null && !dto.getLicenseImages().isEmpty()) {
            dto.getLicenseImages()
                    .forEach(
                            img -> {
                                if (img.getImagePath() != null) {
                                    img.setImagePath(
                                            fileStorageService.getFriendsImageUrl(
                                                    img.getImagePath()));
                                }
                            });
        }
        return dto;
    }

    /**
     * 관리자 전용: 특정 베네핏 파트너의 상세 정보를 조회합니다. Status에 상관없이 모든 상태의 베네핏 파트너를 조회할 수 있습니다.
     *
     * @param partnerId 베네핏 파트너 ID
     * @return 베네핏 파트너 상세 정보 응답 데이터
     * @throws BusinessLogicException 베네핏 파트너를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<BenefitPartnerDetailResponse> getBenefitPartnerDetailByAdmin(Long partnerId) {
        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        BenefitPartnerDetailResponse response = benefitPartnerMapper.toDetailDto(benefitPartner);

        return new RsData<>("200", "베네핏 파트너 정보를 조회했습니다.", convertPathsToUrls(response));
    }

    /**
     * 특정 사용자가 등록한 매장 목록을 조회합니다. (마이페이지용) 이미지 경로 보정 및 반려 사유를 포함하여 반환합니다.
     *
     * @param userId 현재 로그인한 사용자의 ID
     * @return 사용자의 매장 신청 내역 리스트
     */
    @Transactional(readOnly = true)
    public RsData<List<MyFriendsResponse>> getMyStores(Long userId) {
        List<BenefitPartner> stores =
                benefitPartnerRepository.findAllByUserIdOrderByCreatedAtDesc(userId);

        List<MyFriendsResponse> response =
                stores.stream()
                        .map(
                                store -> {
                                    String fullPath =
                                            fileStorageService.getFriendsImageUrl(store.getPhoto());

                                    return MyFriendsResponse.builder()
                                            .id(store.getId())
                                            .businessName(store.getBusinessName())
                                            .roadAddress(store.getRoadAddress())
                                            .photo(fullPath)
                                            .status(store.getStatus().name())
                                            .rejectionReason(store.getRejectionReason())
                                            .createdAt(store.getCreatedAt())
                                            .build();
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "내 매장 목록을 조회했습니다.", response);
    }

    private static final List<String> VEGAN_KEYWORDS = List.of("비건", "vegan", "素食", "ビーガン");
    private static final List<String> HALAL_KEYWORDS = List.of("할랄", "halal", "清真", "ハラール");

    @Transactional(readOnly = true)
    public RsData<List<BenefitPartnerDetailResponse>> getSortedFriends(
            FriendsSearchRequest request) {

        boolean isVegan = false;
        boolean isHalal = false;
        PartnerCategory category = null;

        String sortType = request.getSort();
        String keyword = request.getKeyword();
        String categoryStr = request.getCategory();

        if (keyword != null && !keyword.isBlank()) {
            keyword = keyword.replaceAll("\\s+", "").toLowerCase();
            isVegan = VEGAN_KEYWORDS.stream().anyMatch(keyword::contains);
            isHalal = HALAL_KEYWORDS.stream().anyMatch(keyword::contains);
        }

        if (categoryStr != null && !categoryStr.isBlank()) {
            try {
                category = PartnerCategory.valueOf(categoryStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                category = null;
            }
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");

        List<BenefitPartner> partners;

        if (category == null) {
            partners = benefitPartnerRepository.searchSmart(keyword, false, false, null, sort);
        } else {
            partners =
                    switch (category) {
                        case FOOD ->
                                benefitPartnerRepository.searchFood(
                                        keyword,
                                        request.getWho(),
                                        request.getCraving(),
                                        request.getCheck(),
                                        sort);
                        case SHOPPING ->
                                benefitPartnerRepository.searchShopping(
                                        keyword,
                                        request.getType(),
                                        request.getItem(),
                                        request.getVibe(),
                                        sort);
                        case BEAUTY ->
                                benefitPartnerRepository.searchBeauty(
                                        keyword,
                                        request.getWho(),
                                        request.getGoal(),
                                        request.getVibe(),
                                        sort);
                        case STAY ->
                                benefitPartnerRepository.searchStay(
                                        keyword,
                                        request.getTrip(),
                                        request.getLocation(),
                                        request.getType(),
                                        sort);
                        default ->
                                benefitPartnerRepository.searchSmart(
                                        keyword, false, false, category, sort);
                    };
        }

        List<BenefitPartnerDetailResponse> response =
                partners.stream()
                        .map(
                                partner -> {
                                    BenefitPartnerDetailResponse dto =
                                            benefitPartnerMapper.toDetailDto(partner);
                                    double avgRating =
                                            postService.getAverageRating(partner.getId());
                                    dto.setRating(avgRating);
                                    long reviewCount = postService.getReviewCount(partner.getId());
                                    dto.setReviewCount((int) reviewCount);
                                    if (partner.getMenus() != null
                                            && !partner.getMenus().isEmpty()) {
                                        long min =
                                                partner.getMenus().stream()
                                                        .filter(PartnerMenu::isMainService)
                                                        .mapToLong(PartnerMenu::getPrice)
                                                        .filter(p -> p > 100)
                                                        .min()
                                                        .orElse(0);
                                        dto.setMinPrice((int) min);
                                    } else {
                                        dto.setMinPrice(0);
                                    }
                                    return dto;
                                })
                        .map(this::convertPathsToUrls)
                        .collect(Collectors.toList());

        if ("rating".equals(sortType)) {
            response =
                    response.stream()
                            .sorted(
                                    Comparator.comparingDouble(
                                                    BenefitPartnerDetailResponse::getRating)
                                            .reversed())
                            .collect(Collectors.toList());
        }

        if ("review".equals(sortType)) {
            response =
                    response.stream()
                            .sorted(
                                    Comparator.comparingLong(
                                                    BenefitPartnerDetailResponse::getReviewCount)
                                            .reversed())
                            .collect(Collectors.toList());
        }

        String budget = request.getBudget();
        if (budget != null && !"ALL".equals(budget)) {
            response =
                    response.stream()
                            .filter(
                                    dto -> {
                                        int price = dto.getMinPrice();
                                        if (price <= 0) return false;

                                        PartnerCategory currentCat = dto.getCategory();
                                        return switch (currentCat) {
                                            case FOOD -> {
                                                if ("LOW".equals(budget)) yield price < 10000;
                                                if ("MID".equals(budget))
                                                    yield price >= 10000 && price < 30000;
                                                if ("HIGH".equals(budget))
                                                    yield price >= 30000 && price < 70000;
                                                if ("LUXURY".equals(budget)) yield price >= 100000;
                                                if ("GOOD".equals(budget)) {
                                                    String tagline = dto.getStoreTagline();
                                                    yield tagline != null
                                                            && tagline.contains("GOOD_PRICE");
                                                }
                                                yield true;
                                            }
                                            case STAY -> {
                                                if ("LOW".equals(budget)) yield price < 50000;
                                                if ("MID".equals(budget))
                                                    yield price >= 50000 && price < 100000;
                                                if ("HIGH".equals(budget))
                                                    yield price >= 100000 && price < 200000;
                                                if ("LUXURY".equals(budget))
                                                    yield price >= 200000 && price < 400000;
                                                if ("PREMIUM".equals(budget)) yield price >= 400000;
                                                yield true;
                                            }
                                            case BEAUTY -> {
                                                if ("LOW".equals(budget)) yield price < 100000;
                                                if ("MID".equals(budget))
                                                    yield price >= 100000 && price < 300000;
                                                if ("HIGH".equals(budget)) yield price >= 300000;
                                                yield true;
                                            }
                                            default -> true;
                                        };
                                    })
                            .collect(Collectors.toList());
        }

        return new RsData<>("200", "정렬된 목록 조회 성공", response);
    }

    private void deleteAllPhysicalFiles(BenefitPartner partner) {
        List<String> pathsToDelete = new ArrayList<>();

        if (partner.getPhoto() != null && !partner.getPhoto().isEmpty()) {
            pathsToDelete.add(partner.getPhoto());
        }

        if (partner.getImages() != null) {
            partner.getImages()
                    .forEach(
                            img -> {
                                if (img.getImagePath() != null)
                                    pathsToDelete.add(img.getImagePath());
                            });
        }

        if (partner.getMenus() != null) {
            partner.getMenus()
                    .forEach(
                            menu -> {
                                if (menu.getMenuPhoto() != null)
                                    pathsToDelete.add(menu.getMenuPhoto());
                            });
        }

        if (partner.getLicenseImages() != null) {
            partner.getLicenseImages()
                    .forEach(
                            lic -> {
                                if (lic.getImagePath() != null)
                                    pathsToDelete.add(lic.getImagePath());
                            });
        }

        if (!pathsToDelete.isEmpty()) {
            fileStorageService.deleteImages(pathsToDelete);
        }
    }

    public Long createUpdateRequest(
            FriendsEditInformationRequest dto, List<MultipartFile> images, Long userId) {
        BenefitPartner partner =
                benefitPartnerRepository
                        .findById(dto.getFriendsId())
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        User user = userService.findById(userId);

        List<String> imagePaths = fileStorageService.saveImages(images);

        FriendsEditInformation updateRequest =
                FriendsEditInformation.builder()
                        .benefitPartner(partner)
                        .user(user)
                        .content(dto.getContent())
                        .status(FriendsEditInformation.RequestStatus.PENDING)
                        .images(new ArrayList<>())
                        .build();

        imagePaths.forEach(
                path -> {
                    FriendsEditInformationImage imgEntity =
                            FriendsEditInformationImage.builder()
                                    .imagePath(path)
                                    .updateRequest(updateRequest)
                                    .build();
                    updateRequest.getImages().add(imgEntity);
                });

        return friendsEditInformationRepository.save(updateRequest).getId();
    }

    public List<FriendsEditInformation> getAdminEditRequests(String status) {
        if (status == null || status.equals("ALL") || status.isEmpty()) {
            return friendsEditInformationRepository.findAllByOrderByCreatedAtDesc();
        }
        FriendsEditInformation.RequestStatus requestStatus =
                FriendsEditInformation.RequestStatus.valueOf(status);
        return friendsEditInformationRepository.findAllByStatusOrderByCreatedAtDesc(requestStatus);
    }

    @Transactional
    public void updateRequestStatus(Long requestId, String status, String reason) {
        FriendsEditInformation request =
                friendsEditInformationRepository
                        .findById(requestId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.REQUEST_NOT_FOUND));

        FriendsEditInformation.RequestStatus requestStatus =
                FriendsEditInformation.RequestStatus.valueOf(status);
        request.updateStatus(requestStatus, reason);
    }

    @Transactional(readOnly = true)
    public RsData<List<BenefitPartnerDetailResponse>> getNearbyFriends(
            Double lat, Double lng, Double radius) {
        List<BenefitPartner> partners =
                benefitPartnerRepository.findNearbyPartners(lat, lng, radius);

        List<BenefitPartnerDetailResponse> response =
                partners.stream()
                        .map(
                                partner -> {
                                    BenefitPartnerDetailResponse dto =
                                            benefitPartnerMapper.toDetailDto(partner);
                                    dto.setPhoto(
                                            fileStorageService.getFriendsImageUrl(
                                                    partner.getPhoto()));
                                    dto.setRating(postService.getAverageRating(partner.getId()));
                                    return dto;
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "주변 매장 목록을 조회했습니다.", response);
    }

    @Transactional(readOnly = true)
    public RsData<List<BenefitPartnerDetailResponse>> getTopRatedPerCategory() {
        List<PartnerCategory> categories =
                List.of(
                        PartnerCategory.FOOD,
                        PartnerCategory.SHOPPING,
                        PartnerCategory.STAY,
                        PartnerCategory.BEAUTY);

        List<BenefitPartnerDetailResponse> result = new ArrayList<>();

        for (PartnerCategory category : categories) {
            List<BenefitPartner> partners =
                    benefitPartnerRepository.findAllByStatusAndCategory(Status.APPROVED, category);

            partners.stream()
                    .map(
                            partner -> {
                                BenefitPartnerDetailResponse dto =
                                        benefitPartnerMapper.toDetailDto(partner);
                                dto.setRating(postService.getAverageRating(partner.getId()));
                                return convertPathsToUrls(dto);
                            })
                    .max(Comparator.comparingDouble(BenefitPartnerDetailResponse::getRating))
                    .ifPresent(result::add);
        }

        return new RsData<>("200", "카테고리별 추천 목록 조회 성공", result);
    }

    @Transactional
    public void updatePromotedStatus(Long partnerId, boolean isPromoted) {
        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        benefitPartner.setPromoted(isPromoted);
    }

    @Transactional(readOnly = true)
    public RsData<BenefitPartnerDetailResponse> getRandomPromotedFriends() {
        List<BenefitPartner> promotedPartners = benefitPartnerRepository.findAllByIsPromotedTrue();

        if (promotedPartners.isEmpty()) {
            return new RsData<>("404", "홍보 중인 매장이 없습니다.", null);
        }

        java.util.Collections.shuffle(promotedPartners);
        BenefitPartner partner = promotedPartners.get(0);

        BenefitPartnerDetailResponse dto = benefitPartnerMapper.toDetailDto(partner);
        dto.setPhoto(fileStorageService.getFriendsImageUrl(partner.getPhoto()));

        return new RsData<>("200", "홍보 매장 조회 성공", dto);
    }

    @Transactional(readOnly = true)
    public List<BenefitPartnerDetailResponse.SitemapDto> getSitemapFriendsList() {
        return benefitPartnerRepository.findSitemapData();
    }

    @Transactional
    public void deleteBenefitPartnerByAdmin(Long id, String reason) {
        BenefitPartner partner =
                benefitPartnerRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.STORE_NOT_FOUND));

        User author = partner.getUser();

        if (author != null) {
            notificationService.sendNotification(author, DomainType.STORE, "매장(파트너) 삭제 알림", reason);
        }

        // 4. 삭제
        benefitPartnerRepository.delete(partner);
        benefitPartnerRepository.flush();
    }
}
