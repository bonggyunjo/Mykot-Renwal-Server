package com.mrpd.server.domain.expert.service;

import com.mrpd.server.domain.expert.dto.request.CreateExpertRequest;
import com.mrpd.server.domain.expert.dto.request.UpdateExpertRequest;
import com.mrpd.server.domain.expert.dto.response.CreateExpertResponse;
import com.mrpd.server.domain.expert.dto.response.ExpertDetailResponse;
import com.mrpd.server.domain.expert.entity.Expert;
import com.mrpd.server.domain.expert.mapper.ExpertMapper;
import com.mrpd.server.domain.expert.repository.ExpertRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 전문가(Expert) 관련 비즈니스 로직을 처리하는 서비스 클래스 전문가 정보의 생성, 조회, 수정, 삭제 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExpertService {

    private final ExpertRepository expertRepository;
    private final UserService userService;
    private final ExpertMapper expertMapper;
    private final FileStorageService fileStorageService;

    /**
     * 새로운 전문가 정보를 생성합니다. 현재 로그인한 사용자를 전문가로 등록합니다.
     *
     * @param request 전문가 정보 생성 요청 데이터 (이름, 이메일, 전화번호, 지역, 전문분야 등)
     * @param userId 전문가 정보를 등록할 사용자의 ID
     * @return 생성된 전문가 정보 응답 데이터 (201 상태 코드)
     * @throws BusinessLogicException 사용자를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<CreateExpertResponse> createExpert(CreateExpertRequest request, Long userId) {
        User user = userService.findById(userId);

        if (expertRepository.findByUserId(userId).isPresent()) {
            throw new BusinessLogicException(ExceptionCode.EXPERT_ALREADY_REGISTERED);
        }

        List<String> documentPaths =
                fileStorageService.saveExpertDocuments(request.getDocumentImages());

        try {
            Expert expert = expertMapper.toEntity(request);

            expert.setUser(user);
            expert.setDocumentImages(documentPaths);

            Expert saved = expertRepository.save(expert);

            CreateExpertResponse response = expertMapper.toCreateExpertDto(saved);
            response.setDocumentImages(
                    fileStorageService.getExpertDocumentUrls(saved.getDocumentImages()));

            return new RsData<>("201", "전문가 정보가 등록되었습니다.", response);
        } catch (Exception e) {
            fileStorageService.deleteExpertDocuments(documentPaths);
            throw e;
        }
    }

    /**
     * 승인된 모든 전문가 정보를 조회합니다. Status가 APPROVED인 전문가만 조회됩니다.
     *
     * @return 승인된 전문가 상세 정보 리스트
     */
    @Transactional
    public RsData<List<ExpertDetailResponse>> getAllExperts() {
        List<Expert> experts = expertRepository.findAllByStatus(Status.APPROVED);

        List<ExpertDetailResponse> response =
                experts.stream()
                        .map(
                                expert -> {
                                    ExpertDetailResponse dto = expertMapper.toDetailDto(expert);
                                    dto.setDocumentImages(
                                            fileStorageService.getExpertDocumentUrls(
                                                    expert.getDocumentImages()));
                                    return dto;
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "전문가 목록을 조회했습니다.", response);
    }

    /**
     * 특정 전문가의 상세 정보를 조회합니다. Status가 APPROVED인 전문가만 조회 가능합니다.
     *
     * @param expertId 전문가 ID
     * @return 전문가 상세 정보 응답 데이터
     * @throws BusinessLogicException 전문가를 찾을 수 없거나 승인되지 않은 경우
     */
    @Transactional
    public RsData<ExpertDetailResponse> getExpertDetail(Long expertId) {
        Expert expert =
                expertRepository
                        .findById(expertId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.EXPERT_NOT_FOUND));

        if (expert.getStatus() != Status.APPROVED) {
            throw new BusinessLogicException(ExceptionCode.EXPERT_NOT_APPROVED);
        }

        ExpertDetailResponse response = expertMapper.toDetailDto(expert);
        response.setDocumentImages(
                fileStorageService.getExpertDocumentUrls(expert.getDocumentImages()));

        return new RsData<>("200", "전문가 정보를 조회했습니다.", response);
    }

    /**
     * 전문가 정보를 수정합니다. Status가 APPROVED인 전문가만 수정 가능합니다.
     *
     * @param expertId 수정할 전문가 ID
     * @param request 수정 요청 DTO
     * @param userId 현재 로그인한 사용자 ID
     * @return 수정된 전문가 상세 정보
     * @throws BusinessLogicException 전문가를 찾을 수 없거나, 작성자가 아니거나, 승인되지 않은 경우
     */
    @Transactional
    public RsData<ExpertDetailResponse> updateExpert(
            Long expertId, UpdateExpertRequest request, Long userId) {
        Expert expert =
                expertRepository
                        .findById(expertId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.EXPERT_NOT_FOUND));

        if (!expert.getUser().getId().equals(userId)) {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }

        if (expert.getStatus() != Status.APPROVED) {
            throw new BusinessLogicException(ExceptionCode.EXPERT_NOT_APPROVED);
        }

        List<String> newDocumentPaths = null;
        List<String> oldDocumentPaths = null;

        if (request.getDocumentImages() != null && !request.getDocumentImages().isEmpty()) {
            newDocumentPaths = fileStorageService.saveExpertDocuments(request.getDocumentImages());
            oldDocumentPaths =
                    expert.getDocumentImages() != null
                            ? new ArrayList<>(expert.getDocumentImages())
                            : new ArrayList<>();
        }

        try {
            expertMapper.updateEntity(request, expert);

            if (newDocumentPaths != null) {
                expert.setDocumentImages(newDocumentPaths);
            }

            Expert updated = expertRepository.save(expert);

            if (newDocumentPaths != null) {
                fileStorageService.deleteExpertDocuments(oldDocumentPaths);
            }

            ExpertDetailResponse response = expertMapper.toDetailDto(updated);
            response.setDocumentImages(
                    fileStorageService.getExpertDocumentUrls(updated.getDocumentImages()));
            return new RsData<>("200", "전문가 정보가 수정되었습니다.", response);
        } catch (Exception e) {
            if (newDocumentPaths != null) {
                fileStorageService.deleteExpertDocuments(newDocumentPaths);
            }
            throw e;
        }
    }

    @Transactional
    public RsData<ExpertDetailResponse> changeStatus(Long expertId, Status status) {

        Expert expert =
                expertRepository
                        .findById(expertId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.EXPERT_NOT_FOUND));

        expert.setStatus(status);

        expertRepository.save(expert);

        ExpertDetailResponse response = expertMapper.toDetailDto(expert);

        return new RsData<>("200", "해당 전문가의 상태를 변경하였습니다.", response);
    }

    /**
     * 관리자 전용: 전문가 정보를 수정합니다. 작성자 체크 없이 수정 가능합니다.
     *
     * @param expertId 수정할 전문가의 ID
     * @param request 전문가 정보 수정 요청 데이터
     * @return 수정된 전문가 정보 응답 데이터
     * @throws BusinessLogicException 전문가를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<ExpertDetailResponse> updateExpertByAdmin(
            Long expertId, CreateExpertRequest request) {
        Expert expert =
                expertRepository
                        .findById(expertId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.EXPERT_NOT_FOUND));

        expert.setName(request.getName());
        expert.setEmail(request.getEmail());
        expert.setPhone(request.getPhone());
        expert.setCity(request.getCity());
        expert.setBio(request.getBio());
        expert.setHours(request.getHours());
        expert.setTimezone(request.getTimezone());
        expert.setRegion(request.getRegion());
        expert.setMeet(request.getMeet());
        expert.setPolicy(request.getPolicy());
        expert.setVisibility(request.getVisibility());
        expert.setSpecialty(request.getSpecialty());
        if (request.getWebsite() != null) {
            expert.setWebsite(request.getWebsite());
        }

        Expert saved = expertRepository.save(expert);
        ExpertDetailResponse response = expertMapper.toDetailDto(saved);

        return new RsData<>("200", "전문가 정보가 수정되었습니다.", response);
    }

    /**
     * 전문가 정보를 삭제합니다. 작성자만 삭제 가능합니다.
     *
     * @param expertId 삭제할 전문가 ID
     * @param userId 현재 로그인한 사용자 ID
     * @return 삭제 성공 응답
     * @throws BusinessLogicException 전문가를 찾을 수 없거나 작성자가 아닌 경우
     */
    @Transactional
    public RsData<?> deleteExpert(Long expertId, Long userId) {
        Expert expert =
                expertRepository
                        .findById(expertId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.EXPERT_NOT_FOUND));

        if (!expert.getUser().getId().equals(userId)) {
            throw new BusinessLogicException(ExceptionCode.NOT_OWNER);
        }

        if (expert.getDocumentImages() != null && !expert.getDocumentImages().isEmpty()) {
            fileStorageService.deleteExpertDocuments(expert.getDocumentImages());
        }

        expertRepository.delete(expert);

        return new RsData<>("200", "전문가 정보가 삭제되었습니다.", null);
    }

    /**
     * 관리자 전용: 모든 상태의 전문가 정보를 조회합니다. Status에 상관없이 모든 전문가를 조회합니다.
     *
     * @return 모든 상태의 전문가 상세 정보 리스트
     */
    @Transactional
    public RsData<List<ExpertDetailResponse>> getAllExpertsByAdmin() {
        List<Expert> experts = expertRepository.findAll();

        List<ExpertDetailResponse> response =
                experts.stream()
                        .map(
                                expert -> {
                                    ExpertDetailResponse dto = expertMapper.toDetailDto(expert);
                                    dto.setDocumentImages(
                                            fileStorageService.getExpertDocumentUrls(
                                                    expert.getDocumentImages()));
                                    return dto;
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "전문가 목록을 조회했습니다.", response);
    }

    /**
     * 관리자 전용: 특정 전문가의 상세 정보를 조회합니다. Status에 상관없이 모든 상태의 전문가를 조회할 수 있습니다.
     *
     * @param expertId 전문가 ID
     * @return 전문가 상세 정보 응답 데이터
     * @throws BusinessLogicException 전문가를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<ExpertDetailResponse> getExpertDetailByAdmin(Long expertId) {
        Expert expert =
                expertRepository
                        .findById(expertId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.EXPERT_NOT_FOUND));

        ExpertDetailResponse response = expertMapper.toDetailDto(expert);
        response.setDocumentImages(
                fileStorageService.getExpertDocumentUrls(expert.getDocumentImages()));

        return new RsData<>("200", "전문가 정보를 조회했습니다.", response);
    }

    /**
     * 관리자 전용: 전문가 정보를 삭제합니다. 작성자 체크 없이 삭제 가능합니다.
     *
     * @param expertId 삭제할 전문가의 ID
     * @return 삭제 성공 응답
     * @throws BusinessLogicException 전문가를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<?> deleteExpertByAdmin(Long expertId) {
        Expert expert =
                expertRepository
                        .findById(expertId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.EXPERT_NOT_FOUND));

        if (expert.getDocumentImages() != null && !expert.getDocumentImages().isEmpty()) {
            fileStorageService.deleteExpertDocuments(expert.getDocumentImages());
        }

        expertRepository.delete(expert);

        return new RsData<>("200", "전문가 정보가 삭제되었습니다.", null);
    }
}
