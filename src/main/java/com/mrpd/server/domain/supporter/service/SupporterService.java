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

    @Transactional
    public void apply(Long userId, SupporterRequest request) {
        if (supporterRepository.existsByUserIdAndStatus(userId, Status.PENDING)) {
            throw new BusinessLogicException(ExceptionCode.ALREADY_APPLIED_SUPPORTER);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        Supporter supporter = supporterMapper.toEntity(request);
        supporter.setUser(user);
        supporter.setStatus(Status.PENDING);

        supporterRepository.save(supporter);
    }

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

    @Transactional
    public void evaluate(Long id, Status status, String comment) {
        Supporter supporter = supporterRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.SUPPORTER_APPLICATION_NOT_FOUND));

        supporter.setStatus(status);
        supporter.setAdminComment(comment);

        if (status == Status.APPROVED) {
            User user = supporter.getUser();
            user.setRole(Role.SUPPORTER);
        }
    }
}