package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.loginhistory.dto.LoginHistoryPageResponse;
import com.mrpd.server.domain.loginhistory.repository.LoginHistoryRepository;
import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.user.dto.request.UpdateUserRequest;
import com.mrpd.server.domain.user.dto.response.UserDetailResponse;
import com.mrpd.server.domain.user.dto.response.UserListResponse;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.domain.user.repository.WithdrawalLogRepository;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserService userService;
    private final LoginHistoryService loginHistoryService;
    private final LoginHistoryRepository loginHistoryRepository;
    private final UserRepository userRepository;
    private final WithdrawalLogRepository withdrawalLogRepository;

    /** 관리자 전용: 사용자 목록 조회 (각 사용자의 누적 체류 시간 포함) */
    public RsData<List<UserListResponse>> getUserList() {
        List<User> users = userRepository.findAll();

        List<UserListResponse> responses =
                users.stream()
                        .map(
                                user -> {
                                    Long totalDuration =
                                            loginHistoryRepository.sumStayDurationByUserId(
                                                    user.getId());

                                    String withdrawalType = null;
                                    if (user.getNickname().startsWith("del_")) {
                                        withdrawalType =
                                                withdrawalLogRepository
                                                        .findFirstByUserIdOrderByCreatedAtDesc(
                                                                user.getId())
                                                        .map(
                                                                log ->
                                                                        log.getWithdrawalType()
                                                                                .name()) // Enum을
                                                        // 문자열로 변환
                                                        .orElse(null);
                                    }

                                    return UserListResponse.builder()
                                            .id(user.getId())
                                            .accountId(user.getAccountId())
                                            .email(user.getEmail())
                                            .nickName(user.getNickname())
                                            .name(user.getName())
                                            .phoneNum(user.getPhone())
                                            .role(
                                                    user.getRoles().stream()
                                                            .map(Role::name)
                                                            .collect(Collectors.joining(", ")))
                                            .createdAt(user.getCreatedAt())
                                            .language(user.getLanguage())
                                            .totalStayDuration(
                                                    totalDuration != null ? totalDuration : 0L)
                                            .withdrawalType(withdrawalType)
                                            .build();
                                })
                        .collect(Collectors.toList());

        return new RsData<>("200", "유저 목록을 조회했습니다.", responses);
    }

    /** 관리자 전용: 사용자 상세 조회 (누적 시간 포함) */
    public RsData<UserDetailResponse> getUserDetail(Long userId) {
        UserDetailResponse baseDetail = userService.getUserDetail(userId).getData();

        Long totalSeconds = loginHistoryRepository.sumStayDurationByUserId(userId);

        UserDetailResponse response =
                UserDetailResponse.builder()
                        .id(baseDetail.getId())
                        .accountId(baseDetail.getAccountId())
                        .email(baseDetail.getEmail())
                        .nickname(baseDetail.getNickname())
                        .name(baseDetail.getName())
                        .phone(baseDetail.getPhone())
                        .profile(baseDetail.getProfile())
                        .roles(baseDetail.getRoles())
                        .ssoProvider(baseDetail.getSsoProvider())
                        .createdAt(baseDetail.getCreatedAt())
                        .modifiedAt(baseDetail.getModifiedAt())
                        .language(baseDetail.getLanguage())
                        .totalStayDuration(totalSeconds != null ? totalSeconds : 0L)
                        .build();

        return new RsData<>("200", "사용자 상세 정보를 조회했습니다.", response);
    }

    /** 관리자 전용: 사용자 정보 수정 */
    public RsData<UserDetailResponse> updateUser(Long userId, UpdateUserRequest request) {
        return userService.updateUserByAdmin(userId, request);
    }

    /** 관리자 전용: 사용자 정보 삭제 */
    public RsData<?> deleteUser(Long userId) {
        return userService.deleteUserByAdmin(userId);
    }

    /** 관리자 전용: 특정 사용자의 로그인 히스토리 조회 */
    public RsData<LoginHistoryPageResponse> getUserLoginHistory(Long userId, int page, int size) {
        User user = userService.findById(userId);
        String accountId = user.getAccountId();

        return loginHistoryService.getLoginHistoriesByAccountId(accountId, page, size);
    }
}
