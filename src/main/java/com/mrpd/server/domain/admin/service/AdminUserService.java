package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.loginhistory.dto.LoginHistoryPageResponse;
import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.user.dto.request.UpdateUserRequest;
import com.mrpd.server.domain.user.dto.response.UserDetailResponse;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserService userService;
    private final LoginHistoryService loginHistoryService;

    /**
     * 관리자 전용: 사용자 목록 조회
     */
    public RsData<?> getUserList(){
        return userService.getUserList();
    }

    /**
     * 관리자 전용: 사용자 상세 조회
     */
    public RsData<UserDetailResponse> getUserDetail(Long userId) {
        return userService.getUserDetail(userId);
    }

    /**
     * 관리자 전용: 사용자 정보 수정
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<UserDetailResponse> updateUser(Long userId, UpdateUserRequest request) {
        return userService.updateUserByAdmin(userId, request);
    }

    /**
     * 관리자 전용: 사용자 정보 삭제
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     */
    public RsData<?> deleteUser(Long userId) {
        return userService.deleteUserByAdmin(userId);
    }

    /**
     * 관리자 전용: 특정 사용자의 로그인 히스토리 조회
     * 권한 체크는 컨트롤러에서 @PreAuthorize로 처리
     * accountId로 조회하여 실패한 로그인 시도도 포함합니다.
     *
     * @param userId 조회할 사용자 ID
     * @param page 페이지 번호 (1부터 시작)
     * @param size 페이지 크기
     * @return 로그인 히스토리 페이지 응답
     */
    public RsData<LoginHistoryPageResponse> getUserLoginHistory(Long userId, int page, int size) {
        // 사용자 존재 여부 확인 및 accountId 가져오기
        User user = userService.findById(userId);
        String accountId = user.getAccountId();
        
        // accountId로 로그인 히스토리 조회 (실패한 로그인 시도도 포함)
        return loginHistoryService.getLoginHistoriesByAccountId(accountId, page, size);
    }
}
