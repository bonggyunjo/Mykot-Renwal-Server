package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.admin.dto.response.DailyJoinCountDto;
import com.mrpd.server.domain.admin.dto.response.OverallStatisticsResponse;
import com.mrpd.server.domain.admin.dto.response.StatusStatisticsResponse;
import com.mrpd.server.domain.admin.dto.response.UserStatisticsResponse;
import com.mrpd.server.domain.expert.repository.ExpertRepository;
import com.mrpd.server.domain.friends.repository.BenefitPartnerRepository;
import com.mrpd.server.domain.joboffer.repository.JobOfferRepository;
import com.mrpd.server.domain.loginhistory.repository.LoginHistoryRepository;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.dto.response.UserListResponse;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.domain.user.repository.WithdrawalLogRepository;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.rsdata.RsData;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 관리자 통계 서비스 다양한 통계 정보를 제공합니다. */
@Service
@RequiredArgsConstructor
public class AdminStatisticsService {

    private final UserRepository userRepository;
    private final ExpertRepository expertRepository;
    private final JobOfferRepository jobOfferRepository;
    private final BenefitPartnerRepository benefitPartnerRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final WithdrawalLogRepository withdrawalLogRepository;
    private final SupporterRepository supporterRepository;
    private final com.mrpd.server.domain.statistics.repository.SiteVisitRepository
            siteVisitRepository;

    /** 유저 통계를 조회합니다. (일간/월간/연간 가입자 및 활성 이용자 통계 포함) */
    public RsData<UserStatisticsResponse> getUserStatistics() {
        Instant now = Instant.now();
        LocalDate today = LocalDate.now();

        /*
        try {
            FileOutputStream fileOutputStream = new FileOutputStream("fileoutputstream.txt");

            fileOutputStream.write("=======================================\n".getBytes());
            fileOutputStream.write(Instant.now().toString().getBytes());
            fileOutputStream.write("\n000\n".getBytes());
            fileOutputStream.write(
                    LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toString().getBytes());
            fileOutputStream.write("\n111\n".getBytes());
            fileOutputStream.write(
                    LocalDate.now()
                            .atStartOfDay()
                            .toInstant(ZoneOffset.of("+09:00"))
                            .toString()
                            .getBytes());
            fileOutputStream.write("\n2222\n".getBytes());
            fileOutputStream.write(
                    LocalDate.now(ZoneOffset.UTC)
                            .atStartOfDay()
                            .toInstant(ZoneOffset.of("+09:00"))
                            .toString()
                            .getBytes());
            fileOutputStream.write("\n333\n".getBytes());
            fileOutputStream.write(
                    LocalDate.now(ZoneOffset.UTC)
                            .atStartOfDay()
                            .toInstant(ZoneOffset.UTC)
                            .toString()
                            .getBytes());
            fileOutputStream.write("=======================================\n".getBytes());
            fileOutputStream.close();
        } catch (Exception e) {
        }
         */
        long todayCount =
                userRepository.countByCreatedAtBetween(
                        today.atStartOfDay().toInstant(ZoneOffset.of("+09:00")), now);
        long monthCount =
                userRepository.countByCreatedAtBetween(
                        today.withDayOfMonth(1).atStartOfDay().toInstant(ZoneOffset.of("+09:00")),
                        now);
        long yearCount =
                userRepository.countByCreatedAtBetween(
                        today.withDayOfYear(1).atStartOfDay().toInstant(ZoneOffset.of("+09:00")),
                        now);

        List<DailyJoinCountDto> weeklyTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate targetDate = today.minusDays(i);
            long count =
                    userRepository.countByCreatedAtBetween(
                            targetDate.atStartOfDay().toInstant(ZoneOffset.of("+09:00")),
                            targetDate.atTime(LocalTime.MAX).toInstant(ZoneOffset.of("+09:00")));
            weeklyTrend.add(
                    new DailyJoinCountDto(
                            targetDate.getMonthValue() + "-" + targetDate.getDayOfMonth(), count));
        }

        List<DailyJoinCountDto> monthlyWeeklyTrend = new ArrayList<>();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        for (int i = 1; i <= 5; i++) {
            LocalDate start = firstDayOfMonth.plusDays((i - 1) * 7);
            if (start.getMonth() != firstDayOfMonth.getMonth()) break;

            LocalDate end = start.plusDays(6);
            if (end.getMonth() != firstDayOfMonth.getMonth()) {
                end = firstDayOfMonth.withDayOfMonth(firstDayOfMonth.lengthOfMonth());
            }

            long count =
                    userRepository.countByCreatedAtBetween(
                            start.atStartOfDay().toInstant(ZoneOffset.of("+09:00")),
                            end.atTime(LocalTime.MAX).toInstant(ZoneOffset.of("+09:00")));
            monthlyWeeklyTrend.add(new DailyJoinCountDto(i + "주", count));

            if (end.getDayOfMonth() == firstDayOfMonth.lengthOfMonth()) break;
        }

        List<DailyJoinCountDto> yearlyMonthlyTrend = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            LocalDate firstDay = LocalDate.of(today.getYear(), i, 1);
            LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());

            long count =
                    userRepository.countByCreatedAtBetween(
                            firstDay.atStartOfDay().toInstant(ZoneOffset.of("+09:00")),
                            lastDay.atTime(LocalTime.MAX).toInstant(ZoneOffset.of("+09:00")));
            yearlyMonthlyTrend.add(new DailyJoinCountDto(i + "월", count));
        }

        long dau =
                loginHistoryRepository.countDistinctUserByLoggedAtBetween(
                        today.atStartOfDay().toInstant(ZoneOffset.of("+09:00")), now);

        long mau =
                loginHistoryRepository.countDistinctUserByLoggedAtBetween(
                        today.withDayOfMonth(1).atStartOfDay().toInstant(ZoneOffset.of("+09:00")),
                        now);

        Double avgStay = loginHistoryRepository.getAverageStayDuration();

        List<Long> reasonCounts = new ArrayList<>();
        reasonCounts.add(
                withdrawalLogRepository.countByReasonType(
                        User.WithdrawalReasonType.INFREQUENT_USE));
        reasonCounts.add(
                withdrawalLogRepository.countByReasonType(
                        User.WithdrawalReasonType.LACK_OF_CONTENT));
        reasonCounts.add(
                withdrawalLogRepository.countByReasonType(
                        User.WithdrawalReasonType.INCONVENIENT_UI));
        reasonCounts.add(
                withdrawalLogRepository.countByReasonType(
                        User.WithdrawalReasonType.COMPETITOR_SERVICE));
        reasonCounts.add(
                withdrawalLogRepository.countByReasonType(
                        User.WithdrawalReasonType.PRIVACY_CONCERNS));
        reasonCounts.add(
                withdrawalLogRepository.countByReasonType(User.WithdrawalReasonType.OTHER));

        List<UserStatisticsResponse.OtherReasonDto> recentOthers =
                withdrawalLogRepository
                        .findTop10ByReasonTypeOrderByCreatedAtDesc(User.WithdrawalReasonType.OTHER)
                        .stream()
                        .map(
                                log ->
                                        UserStatisticsResponse.OtherReasonDto.builder()
                                                .content(log.getDetailReason())
                                                .date(
                                                        log.getCreatedAt()
                                                                .atZone(ZoneOffset.of("+09:00"))
                                                                .toLocalDate()
                                                                .toString())
                                                .userRole(log.getUserRole())
                                                .build())
                        .toList();

        UserStatisticsResponse response =
                UserStatisticsResponse.builder()
                        .totalUsers(userRepository.count())
                        .adminCount(userRepository.countByRolesContaining(Role.ADMIN))
                        .userCount(userRepository.countByRolesContaining(Role.USER))
                        .todayJoinCount(todayCount)
                        .monthJoinCount(monthCount)
                        .yearJoinCount(yearCount)
                        .dau(dau)
                        .mau(mau)
                        .averageStayDuration(avgStay != null ? avgStay : 0.0)
                        .weeklyTrend(weeklyTrend)
                        .monthlyWeeklyTrend(monthlyWeeklyTrend)
                        .yearlyMonthlyTrend(yearlyMonthlyTrend)
                        .withdrawalReasonCounts(reasonCounts)
                        .recentOtherReasons(recentOthers)
                        .build();

        return new RsData<>("200", "유저 통계를 조회했습니다.", response);
    }

    /** 전체 통계를 조회합니다. */
    public RsData<OverallStatisticsResponse> getOverallStatistics() {
        UserStatisticsResponse userStatistics = getUserStatistics().getData();
        StatusStatisticsResponse expertStatistics = getExpertStatistics().getData();
        StatusStatisticsResponse jobOfferStatistics = getJobOfferStatistics().getData();
        StatusStatisticsResponse partnerStatistics = getPartnerStatistics().getData();
        StatusStatisticsResponse supporterStatistics = getSupporterStatistics().getData();

        OverallStatisticsResponse response =
                OverallStatisticsResponse.builder()
                        .userStatistics(userStatistics)
                        .expertStatistics(expertStatistics)
                        .jobOfferStatistics(jobOfferStatistics)
                        .partnerStatistics(partnerStatistics)
                        .supporterStatistics(supporterStatistics)
                        .build();

        return new RsData<>("200", "전체 통계를 조회했습니다.", response);
    }

    /** 전문가 통계를 조회합니다. */
    public RsData<StatusStatisticsResponse> getExpertStatistics() {
        return getStatusStatistics(expertRepository::count, expertRepository::countByStatus);
    }

    /** 구인 구직 통계를 조회합니다. */
    public RsData<StatusStatisticsResponse> getJobOfferStatistics() {
        return getStatusStatistics(jobOfferRepository::count, jobOfferRepository::countByStatus);
    }

    /** 베네핏 파트너 통계를 조회합니다. */
    public RsData<StatusStatisticsResponse> getPartnerStatistics() {
        return getStatusStatistics(
                benefitPartnerRepository::count, benefitPartnerRepository::countByStatus);
    }

    /** 로컬메이트(서포터즈) 통계를 조회합니다. */
    public RsData<StatusStatisticsResponse> getSupporterStatistics() {
        return getStatusStatistics(supporterRepository::count, supporterRepository::countByStatus);
    }

    /** 상태별 통계를 계산하는 공통 로직 */
    private RsData<StatusStatisticsResponse> getStatusStatistics(
            java.util.function.Supplier<Long> totalCount,
            java.util.function.Function<Status, Long> statusCount) {

        long total = totalCount.get();
        long pending = statusCount.apply(Status.PENDING);
        long approved = statusCount.apply(Status.APPROVED);
        long rejected = statusCount.apply(Status.REJECTED);
        long suspended = statusCount.apply(Status.SUSPENDED);
        long processed = approved + rejected;

        double processingRate = total > 0 ? (double) processed / total * 100.0 : 0.0;

        StatusStatisticsResponse response =
                StatusStatisticsResponse.builder()
                        .total(total)
                        .pending(pending)
                        .approved(approved)
                        .rejected(rejected)
                        .suspended(suspended)
                        .processed(processed)
                        .processingRate(Math.round(processingRate * 100.0) / 100.0)
                        .build();

        return new RsData<>("200", "통계를 조회했습니다.", response);
    }

    public RsData<List<UserListResponse>> getJoinersByPeriod(String period) {
        Instant now = Instant.now();
        Instant start;
        LocalDate todayUTC = LocalDate.now();

        switch (period.toLowerCase()) {
            case "today":
                start = todayUTC.atStartOfDay().toInstant(ZoneOffset.of("+09:00"));
                break;
            case "month":
                start =
                        todayUTC.withDayOfMonth(1)
                                .atStartOfDay()
                                .toInstant(ZoneOffset.of("+09:00"));
                break;
            case "year":
                start = todayUTC.withDayOfYear(1).atStartOfDay().toInstant(ZoneOffset.of("+09:00"));
                break;
            default:
                return new RsData<>("400", "잘못된 기간 설정입니다.", null);
        }

        List<User> users = userRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, now);

        List<UserListResponse> response =
                users.stream()
                        .map(
                                user ->
                                        UserListResponse.builder()
                                                .id(user.getId())
                                                .nickName(user.getNickname())
                                                .accountId(user.getAccountId())
                                                .email(user.getEmail())
                                                .createdAt(user.getCreatedAt())
                                                .build())
                        .toList();

        return new RsData<>("200", period + " 가입자 목록을 조회했습니다.", response);
    }

    public RsData<com.mrpd.server.domain.admin.dto.response.VisitorStatisticsResponse>
            getVisitorStatistics() {
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);
        LocalDate startOfYear = today.withDayOfYear(1);

        long todayVisitors = siteVisitRepository.countByVisitDate(today);
        long monthVisitors = siteVisitRepository.countByVisitDateBetween(startOfMonth, today);
        long yearVisitors = siteVisitRepository.countByVisitDateBetween(startOfYear, today);

        long todayLoggedVisitors = siteVisitRepository.countDistinctUserIdByVisitDate(today);
        long monthLoggedVisitors =
                siteVisitRepository.countDistinctUserIdByVisitDateBetween(startOfMonth, today);
        long yearLoggedVisitors =
                siteVisitRepository.countDistinctUserIdByVisitDateBetween(startOfYear, today);

        com.mrpd.server.domain.admin.dto.response.VisitorStatisticsResponse response =
                com.mrpd.server.domain.admin.dto.response.VisitorStatisticsResponse.builder()
                        .todayVisitors(todayVisitors)
                        .monthVisitors(monthVisitors)
                        .yearVisitors(yearVisitors)
                        .todayLoggedVisitors(todayLoggedVisitors)
                        .monthLoggedVisitors(monthLoggedVisitors)
                        .yearLoggedVisitors(yearLoggedVisitors)
                        .build();

        return new RsData<>("200", "방문자 통계를 조회했습니다.", response);
    }

    public RsData<
                    org.springframework.data.domain.Page<
                            com.mrpd.server.domain.admin.dto.response.SiteVisitDto>>
            getVisitorList(org.springframework.data.domain.Pageable pageable) {
        org.springframework.data.domain.Page<com.mrpd.server.domain.admin.dto.response.SiteVisitDto>
                response =
                        siteVisitRepository
                                .findAll(pageable)
                                .map(
                                        visit ->
                                                com.mrpd.server.domain.admin.dto.response
                                                        .SiteVisitDto.builder()
                                                        .id(visit.getId())
                                                        .ipAddress(visit.getIpAddress())
                                                        .userId(visit.getUserId())
                                                        .visitedAt(visit.getVisitedAt())
                                                        .loginStatus(
                                                                visit.getUserId() == null
                                                                        ? "GUEST"
                                                                        : "LOGGED_IN")
                                                        .build());
        return new RsData<>("200", "방문자 목록을 조회했습니다.", response);
    }
}
