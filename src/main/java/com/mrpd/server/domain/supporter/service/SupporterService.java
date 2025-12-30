package com.mrpd.server.domain.supporter.service;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.mapper.SupporterMapper;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupporterService {

    private final SupporterRepository supporterRepository;
    private final UserRepository userRepository;
    private final SupporterMapper supporterMapper;

    /**
     * 로컬 메이트 등록 및 서포터즈 신청 통합 로직
     */
    @Transactional
    public void apply(Long userId, SupporterRequest request) {
        // 1. 중복 신청 확인 (이미 대기 중인 신청이 있거나 이미 승인된 메이트인지 확인)
        if (supporterRepository.existsByUserIdAndStatus(userId, Status.PENDING)) {
            throw new BusinessLogicException(ExceptionCode.ALREADY_APPLIED_SUPPORTER);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        Supporter supporter = supporterMapper.toEntity(request);
        supporter.setUser(user);

        if (request.getIsApplyingForSupporter() != null && request.getIsApplyingForSupporter()) {
            supporter.setStatus(Status.PENDING);
            supporter.setOfficialSupporter(true);
        } else {
            supporter.setStatus(Status.APPROVED);
            supporter.setOfficialSupporter(false);
        }

        supporterRepository.save(supporter);
    }

    /**
     * 관리자용/유저용 목록 조회
     * status=APPROVED로 호출 시 메인 페이지 로컬 메이트 목록으로 활용 가능
     */
    public List<SupporterResponse> getAllApplications(Status status) {
        List<Supporter> supporters;

        if (status != null) {
            supporters = supporterRepository.findAllByStatusOrderByCreatedAtDesc(status);
        } else {
            supporters = supporterRepository.findAll();
        }

        return supporters.stream()
                .map(supporterMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * 관리자 심사 처리 (서포터즈 신청건 전용)
     */
    @Transactional
    public void evaluate(Long id, Status status, String comment) {
        Supporter supporter = supporterRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

        supporter.setStatus(status);
        supporter.setAdminComment(comment);

        if (status == Status.APPROVED) {
            User user = supporter.getUser();
            user.setRole(Role.SUPPORTER);
            supporter.setOfficialSupporter(true);
        }
    }
}