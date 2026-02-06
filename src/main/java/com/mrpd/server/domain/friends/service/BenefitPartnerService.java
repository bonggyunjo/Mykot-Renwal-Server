package com.mrpd.server.domain.friends.service;

import com.mrpd.server.domain.friends.dto.request.CreateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.friends.dto.request.UpdateGoogleReviewRequest;
import com.mrpd.server.domain.friends.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.friends.dto.response.CreateBenefitPartnerResponse;
import com.mrpd.server.domain.friends.dto.response.MyFriendsResponse;
import com.mrpd.server.domain.friends.entity.*;
import com.mrpd.server.domain.friends.mapper.BenefitPartnerMapper;
import com.mrpd.server.domain.friends.repository.BenefitPartnerRepository;
import com.mrpd.server.domain.friends.repository.FriendsImageRepository;
import com.mrpd.server.domain.friends.repository.GoogleReviewsRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.post.service.PostService;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
    private final GoogleReviewsRepository googleReviewsRepository;
    private final FriendsImageRepository friendsImageRepository;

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

        if (licenseImages == null || licenseImages.isEmpty() || licenseImages.get(0).isEmpty()) {
            throw new BusinessLogicException(ExceptionCode.FILE_EMPTY);
        }

        BenefitPartner benefitPartner = benefitPartnerMapper.toEntity(request);
        benefitPartner.setUser(userService.findById(userId));
        benefitPartner.setBusinessNumber(request.getBusinessNumber());

        if (mainImage != null && !mainImage.isEmpty()) {
            String mainPhotoPath =
                    fileStorageService.saveFriendsImage(
                            mainImage, request.getBusinessName(), "대표이미지");
            benefitPartner.setPhoto(mainPhotoPath);
        }

        if (!licenseImages.isEmpty()) {
            List<String> licensePaths =
                    fileStorageService.saveFriendsImages(licenseImages, request.getBusinessName());

            for (String path : licensePaths) {
                FriendsLicenseImage licenseImage =
                        FriendsLicenseImage.builder()
                                .imagePath(path)
                                .benefitPartner(benefitPartner)
                                .build();
                benefitPartner.addLicenseImage(licenseImage);
            }
        }

        if (request.getMenus() != null) {
            int imageIdx = 0;
            for (int i = 0; i < request.getMenus().size(); i++) {
                var menuRequest = request.getMenus().get(i);
                var menuEntity = benefitPartner.getMenus().get(i);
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

        return new RsData<>("201", "마이콧 프렌즈 정보가 등록되었습니다.", response);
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
            response.setImages(images); // DTO에 명시적으로 다시 세팅
        }

        response.setUserId(benefitPartner.getUser().getId());
        response.setPhoto(fileStorageService.getFriendsImageUrl(benefitPartner.getPhoto()));

        double avgRating = postService.getAverageRating(partnerId);
        response.setRating(avgRating);

        // 각 메뉴 이미지 URL 변환
        if (response.getMenus() != null && !benefitPartner.getMenus().isEmpty()) {
            for (int i = 0; i < benefitPartner.getMenus().size(); i++) {
                String menuPhotoPath = benefitPartner.getMenus().get(i).getMenuPhoto();
                // response.getMenus()의 개수와 benefitPartner.getMenus()의 개수가 맞는지 확인 필요
                if (i < response.getMenus().size()) {
                    response.getMenus()
                            .get(i)
                            .setPhoto(fileStorageService.getFriendsImageUrl(menuPhotoPath));
                }
            }
        }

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

        if (!benefitPartner.getUser().getId().equals(userId)) {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }

        String oldPhotoPath = benefitPartner.getPhoto();

        if (mainImage != null && !mainImage.isEmpty()) {
            if (oldPhotoPath != null) {
                saveAsDetailImage(benefitPartner, oldPhotoPath); // 상세 이미지 테이블로 이동
            }

            String newPath =
                    fileStorageService.saveFriendsImage(
                            mainImage, request.getBusinessName(), "main");
            benefitPartner.setPhoto(newPath);
        } else if (request.getPhoto() != null) {
            String relativePath =
                    request.getPhoto().substring(request.getPhoto().indexOf("images/") + 7);
            benefitPartner.setPhoto(relativePath);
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

        // 2. 삭제 요청된 라이선스 이미지 처리
        if (request.getDeletedLicenseIds() != null && !request.getDeletedLicenseIds().isEmpty()) {
            benefitPartner
                    .getLicenseImages()
                    .removeIf(
                            img -> {
                                if (request.getDeletedLicenseIds().contains(img.getId())) {
                                    // 실제 서버 파일 삭제
                                    fileStorageService.deleteImage(img.getImagePath());
                                    return true; // 리스트에서 제거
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
                                    menu.setPrice(menuDto.getPrice());
                                    menu.setMenuDescription(menuDto.getMenuDescription());
                                    menu.setHalal(menuDto.isHalal());
                                    menu.setVegan(menuDto.isVegan());
                                    menu.setSpicyLevel(menuDto.getSpicyLevel());
                                    menu.setMain(menuDto.isMain());

                                    if (menuDto.isPhotoDeleted()) {
                                        fileStorageService.deleteImage(menu.getMenuPhoto());
                                        menu.setMenuPhoto(null);
                                    }

                                    if (menuDto.isHasNewPhoto()
                                            && menuImages != null
                                            && imageIdx[0] < menuImages.size()) {
                                        // 기존 이미지가 있다면 삭제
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
                newMenu.setPrice(menuDto.getPrice());
                newMenu.setMenuDescription(menuDto.getMenuDescription());
                newMenu.setHalal(menuDto.isHalal());
                newMenu.setVegan(menuDto.isVegan());
                newMenu.setSpicyLevel(menuDto.getSpicyLevel());
                newMenu.setMain(menuDto.isMain());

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
        benefitPartner.setBusinessNumber(request.getBusinessNumber());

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

        response.setUserId(saved.getUser().getId());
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

        // 상태 변경
        benefitPartner.setStatus(status);

        if (category != null && !category.isEmpty()) {
            try {
                // 전달받은 문자열이 Enum 상수에 존재하는지 확인하며 변환합니다.
                PartnerCategory partnerCategory = PartnerCategory.valueOf(category);
                benefitPartner.setCategory(partnerCategory);
            } catch (IllegalArgumentException e) {
                // 프론트에서 넘어온 값이 Enum 정의와 다를 경우 예외 처리
                log.error("잘못된 카테고리 값: {}", category);
                throw new BusinessLogicException(ExceptionCode.CATEGORY_NOT_FOUND);
            }
        }

        if (status == Status.REJECTED) {
            benefitPartner.setRejectionReason(reason);
        } else if (status == Status.APPROVED) {
            benefitPartner.setRejectionReason(null);
        }

        // 응답 생성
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
            Long partnerId, UpdateBenefitPartnerRequest request) {
        BenefitPartner benefitPartner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        // 작성자 체크 없이 수정
        benefitPartnerMapper.updateEntity(request, benefitPartner);

        BenefitPartner saved = benefitPartnerRepository.save(benefitPartner);
        BenefitPartnerDetailResponse response = benefitPartnerMapper.toDetailDto(saved);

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

        // 관련 파일 삭제
        if (benefitPartner.getPhoto() != null && !benefitPartner.getPhoto().isEmpty()) {
            fileStorageService.deleteImage(benefitPartner.getPhoto());
        }

        benefitPartnerRepository.delete(benefitPartner);

        return new RsData<>("200", "베네핏 파트너 정보가 삭제되었습니다.", null);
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

        // 관련 파일 삭제
        if (benefitPartner.getPhoto() != null && !benefitPartner.getPhoto().isEmpty()) {
            fileStorageService.deleteImage(benefitPartner.getPhoto());
        }
        if (benefitPartner.getImages() != null) {
            benefitPartner
                    .getImages()
                    .forEach(
                            img -> {
                                if (img.getImagePath() != null) {
                                    fileStorageService.deleteImage(img.getImagePath());
                                }
                            });
        }
        if (benefitPartner.getMenus() != null) {
            benefitPartner
                    .getMenus()
                    .forEach(
                            menu -> {
                                if (menu.getMenuPhoto() != null) { // 필드명 menuPhoto 확인 필요
                                    fileStorageService.deleteImage(menu.getMenuPhoto());
                                }
                            });
        }

        benefitPartnerRepository.delete(benefitPartner);

        return new RsData<>("200", "프렌즈 정보가 삭제되었습니다.", null);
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
        // 1. 대표 이미지
        if (dto.getPhoto() != null) {
            dto.setPhoto(fileStorageService.getFriendsImageUrl(dto.getPhoto()));
        }

        // 2. 상세 이미지 리스트 (images)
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

        // 3. 메뉴 이미지 리스트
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

    /** 구글 리뷰 갱신 로직 */
    @Transactional
    public void updateGoogleReviews(Long partnerId, UpdateGoogleReviewRequest request) {
        // 1. 해당 매장 찾기
        BenefitPartner partner =
                benefitPartnerRepository
                        .findById(partnerId)
                        .orElseThrow(
                                () ->
                                        new BusinessLogicException(
                                                ExceptionCode.BENEFIT_PARTNER_NOT_FOUND));

        // 2. 평점 및 리뷰 수 업데이트 (Friends 테이블 반영)
        partner.setGoogleRating(request.getRating());
        partner.setGoogleReviewCount(request.getReviewCount());

        // 3. 기존 구글 리뷰 삭제
        partner.getGoogleReviews().clear();

        // 4. 새 리뷰 데이터 추가 (GoogleReviews 테이블 반영)
        if (request.getReviews() != null) {
            for (UpdateGoogleReviewRequest.GoogleReviewItem item : request.getReviews()) {
                GoogleReviews googleReview =
                        GoogleReviews.builder()
                                .author(item.getAuthor())
                                .rating(item.getRating())
                                .content(item.getContent())
                                .wroteAt(item.getWroteAt())
                                .benefitPartner(partner)
                                .build();
                partner.addGoogleReview(googleReview);
            }
        }

        // 5. 변경 사항 저장 (Dirty Checking으로 인해 update 쿼리 발생)
        benefitPartnerRepository.save(partner);
    }

    /** 구글 리뷰 조회 로직 */
    public List<UpdateGoogleReviewRequest.GoogleReviewItem> getGoogleReviews(Long partnerId) {
        // 📌 2. reviewRepository 대신 googleReviewsRepository를 사용합니다.
        // findByBenefitPartnerId 메서드를 통해 해당 매장의 리뷰만 가져옵니다.
        return googleReviewsRepository.findByBenefitPartnerId(partnerId).stream()
                .map(
                        review -> {
                            UpdateGoogleReviewRequest.GoogleReviewItem item =
                                    new UpdateGoogleReviewRequest.GoogleReviewItem();
                            item.setAuthor(review.getAuthor());
                            item.setRating(review.getRating());
                            item.setContent(review.getContent());
                            item.setWroteAt(review.getWroteAt());
                            return item;
                        })
                .collect(Collectors.toList());
    }

    /**
     * 특정 사용자가 등록한 매장 목록을 조회합니다. (마이페이지용) 이미지 경로 보정 및 반려 사유를 포함하여 반환합니다.
     *
     * @param userId 현재 로그인한 사용자의 ID
     * @return 사용자의 매장 신청 내역 리스트
     */
    @Transactional(readOnly = true)
    public RsData<List<MyFriendsResponse>> getMyStores(Long userId) {
        // 1. Repository를 통해 해당 사용자의 매장 신청 내역을 최신순으로 조회합니다.
        // 에 정의된 메서드 사용
        List<BenefitPartner> stores =
                benefitPartnerRepository.findAllByUserIdOrderByCreatedAtDesc(userId);

        // 2. 스트림을 사용하여 DTO 변환 및 이미지 경로 보정을 진행합니다.
        List<MyFriendsResponse> response =
                stores.stream()
                        .map(
                                store -> {
                                    // 기존에 구현된 fileStorageService.getFriendsImageUrl을 사용하여
                                    // DB의 상대 경로를 브라우저에서 접근 가능한 Full URL로 변환합니다.
                                    String fullPath =
                                            fileStorageService.getFriendsImageUrl(store.getPhoto());

                                    return MyFriendsResponse.builder()
                                            .id(store.getId())
                                            .businessName(store.getBusinessName())
                                            .roadAddress(store.getRoadAddress())
                                            .photo(fullPath)
                                            .status(store.getStatus().name()) // Enum을 문자열로 변환
                                            .rejectionReason(store.getRejectionReason()) // 반려 사유 포함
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
            String sortType, String keyword, String categoryStr) {
        boolean isVegan = false;
        boolean isHalal = false;
        PartnerCategory category = null;

        if (keyword != null && !keyword.isBlank()) {
            String lowerKeyword = keyword.toLowerCase();
            isVegan = VEGAN_KEYWORDS.stream().anyMatch(lowerKeyword::contains);
            isHalal = HALAL_KEYWORDS.stream().anyMatch(lowerKeyword::contains);
        }

        if (categoryStr != null && !categoryStr.isBlank()) {
            try {
                category = PartnerCategory.valueOf(categoryStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                category = null;
            }
        }

        Sort sort;
        if ("rating".equals(sortType)) {
            sort = Sort.by(Sort.Direction.DESC, "googleRating", "googleReviewCount");
        } else if ("review".equals(sortType)) {
            sort = Sort.by(Sort.Direction.DESC, "createdAt");
        } else {
            sort = Sort.by(Sort.Direction.DESC, "createdAt");
        }

        List<BenefitPartner> partners =
                benefitPartnerRepository.searchSmart(keyword, isVegan, isHalal, category, sort);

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
                                                        .mapToLong(PartnerMenu::getPrice)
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

        if ("review".equals(sortType)) {
            response =
                    response.stream()
                            .sorted(
                                    Comparator.comparingLong(
                                                    BenefitPartnerDetailResponse::getReviewCount)
                                            .reversed())
                            .collect(Collectors.toList());
        }

        return new RsData<>("200", "정렬된 목록 조회 성공", response);
    }
}
