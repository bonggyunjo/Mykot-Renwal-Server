package com.mrpd.server.domain.supporter.service;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupporterService {
    private final SupporterRepository supporterRepository;

    @Transactional
    public void apply(User user, SupporterRequest request) {
        if (supporterRepository.existsByUserIdAndStatus(user.getId(), Status.PENDING)) {
            throw new RuntimeException("이미 심사 중인 신청서가 있습니다.");
        }

        Supporter supporter = Supporter.builder()
                .user(user)
                .name(request.getName())
                .status(Status.PENDING)
                .build();

        supporterRepository.save(supporter);
    }

    /*
    관리자용 승인/반려 기능
     */
    @Transactional
    public void evaluate(Long id, Status status, String comment) {
        Supporter supporter = supporterRepository.findById(id).orElseThrow();
        supporter.setStatus(status);
        supporter.setAdminComment(comment);
    }
}