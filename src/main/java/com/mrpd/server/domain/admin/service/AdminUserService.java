package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.user.dto.request.UpdateUserRequest;
import com.mrpd.server.domain.user.dto.response.UserDetailResponse;
import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserService userService;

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
}
