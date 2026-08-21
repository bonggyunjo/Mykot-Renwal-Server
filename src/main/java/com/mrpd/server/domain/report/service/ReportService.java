package com.mrpd.server.domain.report.service;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postcomment.entity.PostComment;
import com.mrpd.server.domain.postcomment.repository.PostCommentRepository;
import com.mrpd.server.domain.report.dto.request.CreateReportRequest;
import com.mrpd.server.domain.report.entity.Report;
import com.mrpd.server.domain.report.entity.ReportTargetType;
import com.mrpd.server.domain.report.repository.ReportRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostCommentRepository postCommentRepository;

    @Transactional
    public RsData<String> createReport(Long reporterId, CreateReportRequest request) {
        // 1. 중복 신고 검증
        if (reportRepository.existsByReporterIdAndTargetTypeAndTargetId(
                reporterId, request.getTargetType(), request.getTargetId())) {
            throw new RuntimeException("이미 신고한 대상입니다.");
        }

        User reporter =
                userRepository
                        .findById(reporterId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        // 2. 신고 내역 저장
        Report report =
                Report.builder()
                        .reporter(reporter)
                        .targetType(request.getTargetType())
                        .targetId(request.getTargetId())
                        .reason(request.getReason())
                        .detail(request.getDetail())
                        .build();
        reportRepository.save(report);

        // 3. 타겟 엔티티 신고 횟수 증가 및 5회 이상 시 자동 숨김 처리
        handleAutoBlind(request.getTargetType(), request.getTargetId());

        return new RsData<>("201", "신고가 정상적으로 접수되었습니다.", "Success");
    }

    private void handleAutoBlind(ReportTargetType targetType, Long targetId) {
        if (targetType == ReportTargetType.POST) {
            Post post = postRepository.findById(targetId).orElse(null);
            if (post != null) {
                post.setReportCount(post.getReportCount() + 1);
                if (post.getReportCount() >= 5) {
                    post.setHidden(true);
                }
                postRepository.save(post);
            }
        } else if (targetType == ReportTargetType.COMMENT) {
            PostComment comment = postCommentRepository.findById(targetId).orElse(null);
            if (comment != null) {
                comment.setReportCount(comment.getReportCount() + 1);
                if (comment.getReportCount() >= 5) {
                    comment.setHidden(true);
                }
                postCommentRepository.save(comment);
            }
        }
    }
}
