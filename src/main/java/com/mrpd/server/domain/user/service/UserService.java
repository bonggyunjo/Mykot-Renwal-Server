package com.mrpd.server.domain.user.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postcomment.repository.PostCommentRepository;
import com.mrpd.server.domain.postlike.repository.PostLikeRepository;
import com.mrpd.server.domain.user.dto.request.FindAccountIdRequest;
import com.mrpd.server.domain.user.dto.request.LoginRequest;
import com.mrpd.server.domain.user.dto.request.UpdateUserRequest;
import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.request.UserUpdateRequest;
import com.mrpd.server.domain.user.dto.response.*;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.mapper.UserMapper;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.domain.verification.service.VerificationService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.jwt.TokenService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.util.Ut;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final LoginHistoryService loginHistoryService;
    private final FileStorageService fileStorageService;
    private final VerificationService verificationService;
    private final PostRepository postRepository;
    private final PostCommentRepository postCommentRepository;
    private final PostLikeRepository postLikeRepository;

    // 아이디 중복 확인
    public boolean isAccountIdAvailable(String accountId) {
        return !userRepository.existsByAccountId(accountId);
    }

    // 닉네임 중복 확인
    public boolean isNicknameAvailable(String nickname) {
        return !userRepository.existsByNickname(nickname);
    }

    // 이메일 중복 확인
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    @Transactional
    public RsData<?> createUser(UserCreateRequest request, MultipartFile profileImage) {

        Optional<User> checkedUser = userRepository.findByAccountId(request.getAccountId());
        if (checkedUser.isPresent()) {
            throw new BusinessLogicException(ExceptionCode.USER_ALREADY_EXISTS);
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            // 이미 존재하면 에러 발생 ("이미 가입된 이메일입니다")
            throw new BusinessLogicException(ExceptionCode.EMAIL_ALREADY_EXISTS);
        }

        User user = userMapper.toEntity(request);

        if (request.getLanguage() == null || request.getLanguage().isEmpty()) {
            user.setLanguage("ko");
        } else {
            user.setLanguage(request.getLanguage());
        }

        if (profileImage != null && !profileImage.isEmpty()) {
            String profilePath =
                    fileStorageService.saveProfileImageByAccountId(
                            profileImage, request.getAccountId());
            user.setProfile(profilePath);
        }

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
    public RsData<?> login(
            LoginRequest request,
            HttpServletResponse response,
            HttpServletRequest httpServletRequest) {

        // 클라이언트 IP 추출
        String clientIp = Ut.http.getClientIp(httpServletRequest);
        String userAgent = httpServletRequest.getHeader("User-Agent");
        log.info("로그인 시도 - IP: {}, Agent: {}", clientIp, userAgent);

        Optional<User> opUser = userRepository.findByAccountId(request.getAccountId());

        if (opUser.isEmpty()) {
            log.warn(
                    "로그인 실패 - 사용자를 찾을 수 없음. AccountId: {}, IP: {}",
                    request.getAccountId(),
                    clientIp);
            loginHistoryService.recordFailure(
                    request.getAccountId(), clientIp, userAgent, "USER_NOT_FOUND");
            throw new BusinessLogicException(ExceptionCode.USER_NOT_FOUND);
        }

        User user = opUser.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("로그인 실패 - 비밀번호 불일치. AccountId: {}, IP: {}", request.getAccountId(), clientIp);
            loginHistoryService.recordFailure(
                    request.getAccountId(), clientIp, userAgent, "INCORRECT_PASSWORD");
            throw new BusinessLogicException(ExceptionCode.INCORRECT_PASSWORD);
        }

        tokenService.makeAuthCookies(user, response);

        LoginResponse loginResponse =
                LoginResponse.builder()
                        .id(user.getId())
                        .accountId(user.getAccountId())
                        .nickname(user.getNickname())
                        .build();

        // 6. 성공 로그 및 응답 반환
        log.info("로그인 성공 - AccountId: {}, IP: {}", request.getAccountId(), clientIp);
        loginHistoryService.recordSuccess(user, clientIp, userAgent);

        return new RsData<>("200", "로그인하였습니다.", loginResponse);
    }

    /**
     * 사용자 로그아웃을 처리합니다.
     *
     * @param request HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @return 로그아웃 처리 결과
     */
    @Transactional
    public RsData<?> logout(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = getCookieValue(request, "refreshToken");

        if (StringUtils.hasText(refreshToken)) {
            userRepository
                    .findByRefreshToken(refreshToken)
                    .ifPresent(user -> user.setRefreshToken(null));
        }

        tokenService.clearAuthCookies(response);

        return new RsData<>("200", "로그아웃되었습니다.");
    }

    private String getCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    /**
     * 회원 정보를 수정합니다.
     *
     * @param userId 수정할 사용자 ID
     * @param request 수정 요청 DTO
     * @param profileImage 새 프로필 이미지 (선택)
     * @return 수정 결과
     */
    @Transactional
    public RsData<?> updateUser(
            Long userId, UserUpdateRequest request, MultipartFile profileImage) {
        User user = findById(userId);

        userMapper.updateUserFromRequest(request, user);

        if (request.getLanguage() != null && !request.getLanguage().isEmpty()) {
            user.setLanguage(request.getLanguage());
        }

        if (Boolean.TRUE.equals(request.getIsProfileDeleted())) {
            user.setProfile(null);
            // 만약 실제 파일도 지워야 한다면: fileStorageService.delete(기존경로);
        }
        // 새 이미지가 왔으면 -> 덮어쓰기
        else if (profileImage != null && !profileImage.isEmpty()) {
            String profilePath =
                    fileStorageService.saveProfileImageByAccountId(
                            profileImage, user.getAccountId());
            user.setProfile(profilePath);
        }

        User updatedUser = userRepository.save(user);

        return new RsData<>("200", "회원 정보가 수정되었습니다.", userMapper.toUserCreateDto(updatedUser));
    }

    public User findById(Long userId) {
        return userRepository
                .findById(userId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));
    }

    public RsData<List<UserListResponse>> getUserList() {

        List<User> data = userRepository.findAll();

        List<UserListResponse> responses =
                data.stream()
                        .map(
                                user ->
                                        UserListResponse.builder()
                                                .nickName(user.getNickname())
                                                .name(user.getName())
                                                .id(user.getId())
                                                .email(user.getEmail())
                                                .role(user.getRole().getValue())
                                                .accountId(user.getAccountId())
                                                .phoneNum(user.getPhone())
                                                .createdAt(user.getCreatedAt())
                                                .language(user.getLanguage())
                                                .build())
                        .toList();

        return new RsData<>("200", "모든 유저를 조회했습니다.", responses);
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
        String fullProfileUrl = fileStorageService.getProfileImageUrl(user.getProfile());
        UserDetailResponse response =
                UserDetailResponse.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .accountId(user.getAccountId())
                        .email(user.getEmail())
                        .nickname(user.getNickname())
                        .phone(user.getPhone())
                        .profile(fullProfileUrl)
                        .role(user.getRole())
                        .ssoProvider(user.getSsoProvider())
                        .createdAt(user.getCreatedAt())
                        .modifiedAt(user.getModifiedAt())
                        .language(user.getLanguage())
                        .build();

        return new RsData<>("200", "사용자 정보를 조회했습니다.", response);
    }

    /**
     * 관리자 전용: 사용자 정보를 수정합니다. 작성자 체크 없이 수정 가능합니다.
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
        if (request.getName() != null) {
            user.setName(request.getName());
        }

        User saved = userRepository.save(user);

        UserDetailResponse response =
                UserDetailResponse.builder()
                        .id(saved.getId())
                        .accountId(saved.getAccountId())
                        .email(saved.getEmail())
                        .nickname(saved.getNickname())
                        .name(saved.getName())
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
     * 관리자 전용: 사용자 정보를 삭제합니다. 작성자 체크 없이 삭제 가능합니다.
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

    /**
     * 이메일 인증을 통해 아이디를 찾습니다. 이메일로 발송된 인증 코드를 검증한 후, 해당 이메일로 등록된 아이디를 반환합니다.
     *
     * @param request 이메일과 인증 코드를 포함한 요청 데이터
     * @return 찾은 아이디 응답 데이터
     * @throws BusinessLogicException 이메일 인증 실패 또는 사용자를 찾을 수 없는 경우
     */
    @Transactional
    public RsData<FindAccountIdResponse> findAccountIdByEmail(FindAccountIdRequest request) {
        // 1. 인증 코드 검증
        verificationService.verifyCode(request.getEmail(), request.getCode());

        // 2. 이메일로 사용자 조회
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            throw new BusinessLogicException(ExceptionCode.USER_NOT_FOUND);
        }

        User user = userOptional.get();

        // 3. 아이디 반환
        FindAccountIdResponse response =
                FindAccountIdResponse.builder().accountId(user.getAccountId()).build();

        return new RsData<>("200", "아이디를 찾았습니다.", response);
    }

    /**
     * 비밀번호 변경 (현재 비밀번호 검증 포함)
     *
     * @param userId 사용자 ID (PK)
     * @param currentPassword 입력받은 현재 비밀번호
     * @param newPassword 변경할 새 비밀번호
     * @return 변경 결과
     */
    @Transactional
    public RsData<?> updatePassword(Long userId, String currentPassword, String newPassword) {
        User user = findById(userId);

        // 1. 현재 비밀번호가 맞는지 확인
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessLogicException(ExceptionCode.INCORRECT_PASSWORD);
        }

        // 2. 새 비밀번호 암호화 및 저장
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return new RsData<>("200", "비밀번호가 성공적으로 변경되었습니다.");
    }

    /** 사용자가 직접 탈퇴 처리 */
    @Transactional
    public void deleteUserByUser(Long userId, String password) {
        // 1. 사용자 조회
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        // 2. 비밀번호 검증
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessLogicException(ExceptionCode.PASSWORD_MISMATCH);
        }

        // 3. 프로필 이미지 삭제 (이미지가 있다면)
        if (user.getProfile() != null && !user.getProfile().isEmpty()) {
            fileStorageService.deleteProfileImage(user.getProfile());
            user.setProfile(null);
        }

        // 4. 탈퇴 처리 (Soft Delete + Masking)
        user.withdraw(); // 엔티티에 만든 메서드 호출
    }

    /** 내 활동 통계 조회 */
    @Transactional(readOnly = true)
    public RsData<UserStatsResponse> getUserStats(Long userId) {

        // 1. 각 리포지토리에서 countByUserId 메서드를 호출 (없으면 리포지토리에 추가 필요)
        long postCount = postRepository.countByUserId(userId);
        long commentCount = postCommentRepository.countByUserId(userId);
        // "좋아요 한 글"의 개수 (isActive=true 인 것만)
        long likeCount = postLikeRepository.countByUserIdAndIsActiveTrue(userId);

        UserStatsResponse response =
                UserStatsResponse.builder()
                        .postCount(postCount)
                        .commentCount(commentCount)
                        .likeCount(likeCount)
                        .build();

        return new RsData<>("200", "나의 활동 통계를 조회했습니다.", response);
    }
}
