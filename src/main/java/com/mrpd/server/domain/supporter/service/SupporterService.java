package com.mrpd.server.domain.supporter.service;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.Category;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.mapper.SupporterMapper;
import com.mrpd.server.domain.supporter.repository.CategoryRepository;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupporterService {

    private final SupporterRepository supporterRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SupporterMapper supporterMapper;

    /** 로컬 메이트 등록 및 서포터즈 신청 통합 로직 */
    @Transactional
    public void apply(Long userId, SupporterRequest request) {
        if (supporterRepository.existsByUserIdAndStatus(userId, Status.PENDING)) {
            throw new BusinessLogicException(ExceptionCode.ALREADY_APPLIED_SUPPORTER);
        }

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        Supporter supporter = supporterMapper.toEntity(request);
        supporter.setUser(user);

        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            List<Category> categories = categoryRepository.findAllById(request.getCategoryIds());
            supporter.setCategories(categories);
        }

        supporter.setStatus(Status.PENDING);

        if (request.getIsApplyingForSupporter() != null && request.getIsApplyingForSupporter()) {
            supporter.setOfficialSupporter(true);
        } else {
            supporter.setOfficialSupporter(false);
        }

        supporterRepository.save(supporter);
    }

    /** 목록 조회 (APPROVED 상태 등) */
    public List<SupporterResponse> getAllApplications(Status status) {
        List<Supporter> supporters;

        if (status != null) {
            supporters = supporterRepository.findAllByStatusOrderByCreatedAtDesc(status);
        } else {
            supporters = supporterRepository.findAll();
        }

        return supporters.stream().map(supporterMapper::toResponse).collect(Collectors.toList());
    }

    /** 관리자 심사 처리 */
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

            if (supporter.isOfficialSupporter()) {
                user.setRole(Role.SUPPORTER);
            }
        }
    }

    /** 모든 카테고리 목록을 조회하여 DTO로 반환 */
    public List<SupporterResponse.CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(supporterMapper::toCategoryDto)
                .collect(Collectors.toList());
    }

    /** 국가 및 이름 검색 */
    public List<SupporterResponse> getAllApplications(Status status, String search) {
        List<Supporter> supporters;

        if (search != null && !search.trim().isEmpty()) {
            supporters = supporterRepository.findApprovedMatesWithSearch(status, search);
        } else {
            supporters = supporterRepository.findAllByStatusOrderByCreatedAtDesc(status);
        }

        return supporters.stream().map(supporterMapper::toResponse).collect(Collectors.toList());
    }
}
