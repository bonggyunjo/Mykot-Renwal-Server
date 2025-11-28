package com.mrpd.server.domain.user.service;


import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.user.dto.request.LoginRequest;
import com.mrpd.server.domain.user.dto.request.UpdateUserRequest;
import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.response.UserCreateResponse;
import com.mrpd.server.domain.user.dto.response.UserDetailResponse;
import com.mrpd.server.domain.user.dto.response.UserListResponse;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.mapper.UserMapper;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.jwt.TokenService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.util.Ut;
import com.sun.jdi.request.DuplicateRequestException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final LoginHistoryService loginHistoryService;

    @Transactional
    public RsData<?> createUser(UserCreateRequest request){

        Optional<User> checkedUser = userRepository.findByAccountId(request.getAccountId());
        if(!checkedUser.isEmpty()){
            // 임시 중복 예외처리
            throw new DuplicateRequestException("중복되는 코드입니다.");
        }

        User user = userMapper.toEntity(request);

        User saveUser = userRepository.save(user);

        return new RsData<>("200", "성공적으로 회원가입이 완료되었습니다.", userMapper.toUserCreateDto(saveUser));
    }


    /**
     * 사용자 로그인을 처리합니다.
     *
     * @param request 로그인 요청 데이터
     * @param response HTTP 응답 객체
     * @param httpServletRequest http 요청 객체
     * @return 로그인 결과 응답 데이터
     */
    @Transactional
    public RsData<?> login(LoginRequest request, HttpServletResponse response, HttpServletRequest httpServletRequest){

        // 클라이언트 IP 추출
        String clientIp = Ut.http.getClientIp(httpServletRequest);
        String userAgent = httpServletRequest.getHeader("User-Agent");
        log.info("로그인 시도 - IP: {}, Agent: {}", clientIp, userAgent);

        Optional<User> opUser = userRepository.findByAccountId(request.getAccountId());

        if(opUser.isEmpty()){
            log.warn("로그인 실패 - 사용자를 찾을 수 없음. AccountId: {}, IP: {}", request.getAccountId(), clientIp);
            loginHistoryService.recordFailure(request.getAccountId(), clientIp, userAgent, "USER_NOT_FOUND");
            throw new BusinessLogicException(ExceptionCode.USER_NOT_FOUND);
        }

        User user = opUser.get();

        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            log.warn("로그인 실패 - 비밀번호 불일치. AccountId: {}, IP: {}", request.getAccountId(), clientIp);
            loginHistoryService.recordFailure(request.getAccountId(), clientIp, userAgent, "INCORRECT_PASSWORD");
            throw new BusinessLogicException(ExceptionCode.INCORRECT_PASSWORD);
        }

        String accessToken = tokenService.makeAuthCookies(user,response);

        log.info("로그인 성공 - AccountId: {}, IP: {}", request.getAccountId(), clientIp);
        loginHistoryService.recordSuccess(user, clientIp, userAgent);

        return new RsData<>("200","로그인하였습니다.");

    }

    public User findById(Long userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));
    }

    public RsData<List<UserListResponse>> getUserList(){

        List<User> data = userRepository.findAll();

        List<UserListResponse> responses = data.stream().map(
                user -> UserListResponse.builder()
                        .nickName(user.getNickname())
                        .id(user.getId())
                        .email(user.getEmail())
                        .role(user.getRole().getValue())
                        .accountId(user.getAccountId())
                        .phoneNum(user.getPhone())
                        .createdAt(user.getCreatedAt())
                        .build()).toList();

        return new RsData<>("200","모든 유저를 조회했습니다.", responses);
    }

    /**
     * 특정 사용자의 상세 정보를 조회합니다.
     *
     * @param userId 사용자 ID
     * @return 사용자 상세 정보 응답 데이터
     * @throws BusinessLogicException 사용자를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<UserDetailResponse> getUserDetail(Long userId) {
        User user = findById(userId);

        UserDetailResponse response = UserDetailResponse.builder()
                .id(user.getId())
                .accountId(user.getAccountId())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .phone(user.getPhone())
                .profile(user.getProfile())
                .role(user.getRole())
                .ssoProvider(user.getSsoProvider())
                .createdAt(user.getCreatedAt())
                .modifiedAt(user.getModifiedAt())
                .build();

        return new RsData<>("200", "사용자 정보를 조회했습니다.", response);
    }

    /**
     * 관리자 전용: 사용자 정보를 수정합니다.
     * 작성자 체크 없이 수정 가능합니다.
     *
     * @param userId 수정할 사용자의 ID
     * @param request 사용자 정보 수정 요청 데이터
     * @return 수정된 사용자 정보 응답 데이터
     * @throws BusinessLogicException 사용자를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<UserDetailResponse> updateUserByAdmin(Long userId, UpdateUserRequest request) {
        User user = findById(userId);

        // 수정 가능한 필드만 업데이트
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getProfile() != null) {
            user.setProfile(request.getProfile());
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        User saved = userRepository.save(user);

        UserDetailResponse response = UserDetailResponse.builder()
                .id(saved.getId())
                .accountId(saved.getAccountId())
                .email(saved.getEmail())
                .nickname(saved.getNickname())
                .phone(saved.getPhone())
                .profile(saved.getProfile())
                .role(saved.getRole())
                .ssoProvider(saved.getSsoProvider())
                .createdAt(saved.getCreatedAt())
                .modifiedAt(saved.getModifiedAt())
                .build();

        return new RsData<>("200", "사용자 정보가 수정되었습니다.", response);
    }

    /**
     * 관리자 전용: 사용자 정보를 삭제합니다.
     * 작성자 체크 없이 삭제 가능합니다.
     *
     * @param userId 삭제할 사용자의 ID
     * @return 삭제 성공 응답
     * @throws BusinessLogicException 사용자를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<?> deleteUserByAdmin(Long userId) {
        User user = findById(userId);

        userRepository.delete(user);

        return new RsData<>("200", "사용자 정보가 삭제되었습니다.", null);
    }

}
