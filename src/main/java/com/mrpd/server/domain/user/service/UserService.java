package com.mrpd.server.domain.user.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postcomment.repository.PostCommentRepository;
import com.mrpd.server.domain.postlike.repository.PostLikeRepository;
import com.mrpd.server.domain.search.repository.IntegratedSearchRepository;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.dto.request.*;
import com.mrpd.server.domain.user.dto.response.*;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.entity.WithdrawalLog;
import com.mrpd.server.domain.user.mapper.UserMapper;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.domain.user.repository.WithdrawalLogRepository;
import com.mrpd.server.domain.verification.service.VerificationService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.jwt.TokenService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.util.Ut;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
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
    private final WithdrawalLogRepository withdrawalLogRepository;
    private final SupporterRepository supporterRepository;
    private final RouteRepository routeRepository;
    private final IntegratedSearchRepository integratedSearchRepository;

    public boolean isAccountIdAvailable(String accountId) {
        return !userRepository.existsByAccountId(accountId);
    }

    public boolean isNicknameAvailable(String nickname) {
        return !userRepository.existsByNickname(nickname);
    }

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

        String platform = httpServletRequest.getHeader("X-Client-Platform");
        if (!StringUtils.hasText(platform)) platform = "web";
        user.setRefreshTokenByPlatform(platform, null);

        String accessToken = tokenService.makeAuthCookies(user, response, request.isKeepLogin());

        String refreshToken = "";
        for (String header : response.getHeaders("Set-Cookie")) {
            if (header.trim().startsWith("refreshToken=")) {
                String cookieValue = header.split(";")[0].trim();
                refreshToken = cookieValue.substring("refreshToken=".length());
                break;
            }
        }

        LoginResponse loginResponse =
                LoginResponse.builder()
                        .id(user.getId())
                        .accountId(user.getAccountId())
                        .nickname(user.getNickname())
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .build();

        log.info("로그인 성공 - AccountId: {}, IP: {}", request.getAccountId(), clientIp);
        loginHistoryService.recordSuccess(user, clientIp, userAgent);

        return new RsData<>("200", "로그인하였습니다.", loginResponse);
    }

    /** 사용자 로그아웃을 처리합니다. (플랫폼별 컬럼 null 처리 추가) */
    @Transactional
    public RsData<?> logout(HttpServletRequest request, HttpServletResponse response) {
        String headerPlatform = request.getHeader("X-Client-Platform");
        final String platform = StringUtils.hasText(headerPlatform) ? headerPlatform : "web";

        String refreshToken = getCookieValue(request, "refreshToken");
        if (!StringUtils.hasText(refreshToken)) {
            refreshToken = request.getHeader("Refresh-Token");
        }

        if (StringUtils.hasText(refreshToken)) {
            Optional<User> userOpt =
                    "app".equals(platform)
                            ? userRepository.findByAppRefreshToken(refreshToken)
                            : userRepository.findByWebRefreshToken(refreshToken);

            userOpt.ifPresent(
                    user -> {
                        user.setRefreshTokenByPlatform(platform, null);
                        userRepository.save(user);
                        log.info(
                                "로그아웃 처리 완료 - 사용자: {}, 플랫폼: {} 컬럼 null 처리됨",
                                user.getAccountId(),
                                platform);
                    });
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

        if (user.getRoles().contains(Role.GUEST)) {
            user.getRoles().remove(Role.GUEST);
            user.getRoles().add(Role.USER);
        }

        if (request.getLanguage() != null && !request.getLanguage().isEmpty()) {
            user.setLanguage(request.getLanguage());
        }

        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        if (Boolean.TRUE.equals(request.getIsProfileDeleted())) {
            if (user.getProfile() != null) {
                fileStorageService.deleteProfileImage(user.getProfile());
            }
            user.setProfile(null);
        } else if (profileImage != null && !profileImage.isEmpty()) {
            if (user.getProfile() != null) {
                fileStorageService.deleteProfileImage(user.getProfile());
            }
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
                                                .role(
                                                        user.getRoles().stream()
                                                                .map(Role::getValue)
                                                                .collect(
                                                                        java.util.stream.Collectors
                                                                                .joining(", ")))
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
                        .roles(user.getRoles())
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
            if (user.getProfile() != null) {
                fileStorageService.deleteProfileImage(user.getProfile());
            }
            user.setProfile(request.getProfile());
        }
        if (request.getRole() != null) {
            user.getRoles().clear();
            user.getRoles().add(request.getRole());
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
                        .roles(saved.getRoles())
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

        cleanupUserData(userId);

        WithdrawalLog log =
                WithdrawalLog.builder()
                        .userId(user.getId())
                        .userRole(
                                user.getRoles().stream()
                                        .map(Enum::name)
                                        .collect(Collectors.joining(",")))
                        .reasonType(User.WithdrawalReasonType.OTHER)
                        .withdrawalType(WithdrawalLog.WithdrawalType.ADMIN_FORCED)
                        .detailReason("운영자에 의한 강제 탈퇴")
                        .build();
        withdrawalLogRepository.save(log);

        if (user.getProfile() != null && !user.getProfile().isEmpty()) {
            fileStorageService.deleteProfileImage(user.getProfile());
            user.setProfile(null);
        }
        user.getPostLike().clear();
        user.getBookMark().clear();

        user.withdraw();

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
        verificationService.verifyCode(request.getEmail(), request.getCode());

        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            throw new BusinessLogicException(ExceptionCode.USER_NOT_FOUND);
        }

        User user = userOptional.get();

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

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessLogicException(ExceptionCode.INCORRECT_PASSWORD);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return new RsData<>("200", "비밀번호가 성공적으로 변경되었습니다.");
    }

    /** 사용자가 직접 탈퇴 처리 */
    @Transactional
    public void deleteUserByUser(Long userId, UserWithdrawRequest request) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        boolean isSocialUser = user.getSsoProvider() != null;

        if (!isSocialUser) {
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BusinessLogicException(ExceptionCode.PASSWORD_MISMATCH);
            }
        }

        cleanupUserData(userId);

        WithdrawalLog log =
                WithdrawalLog.builder()
                        .userId(user.getId())
                        .userRole(
                                user.getRoles().stream()
                                        .map(Enum::name)
                                        .collect(Collectors.joining(",")))
                        .reasonType(request.getReasonType())
                        .detailReason(request.getDetailReason())
                        .withdrawalType(WithdrawalLog.WithdrawalType.USER_SELF)
                        .build();
        withdrawalLogRepository.save(log);

        if (user.getProfile() != null && !user.getProfile().isEmpty()) {
            fileStorageService.deleteProfileImage(user.getProfile());
            user.setProfile(null);
        }

        user.getPostLike().clear();
        user.getBookMark().clear();
        user.withdraw();
    }

    /** 내 활동 통계 조회 */
    @Transactional(readOnly = true)
    public RsData<UserStatsResponse> getUserStats(Long userId) {

        long postCount = postRepository.countByUserId(userId);
        long commentCount = postCommentRepository.countByUserId(userId);
        long likeCount = postLikeRepository.countByUserIdAndIsActiveTrue(userId);
        long routeCount = routeRepository.countByUserId(userId);

        UserStatsResponse response =
                UserStatsResponse.builder()
                        .postCount(postCount)
                        .commentCount(commentCount)
                        .likeCount(likeCount)
                        .routeCount(routeCount)
                        .build();

        return new RsData<>("200", "나의 활동 통계를 조회했습니다.", response);
    }

    public User findOrCreateSocialUser(
            String email,
            String provider,
            String accountId,
            String nickname,
            String name,
            String phone) {
        return userRepository
                .findByEmail(email)
                .map(
                        user -> {
                            if (user.getSsoProvider() != null
                                    && !user.getSsoProvider().equals(provider)) {
                                throw new BusinessLogicException(
                                        ExceptionCode.EMAIL_ALREADY_EXISTS);
                            }
                            if (user.getSsoProvider() == null) {
                                user.setSsoProvider(provider);
                                return userRepository.save(user);
                            }
                            if (name != null && (user.getName() == null)) {
                                user.setName(name);
                            }
                            return user;
                        })
                .orElseGet(
                        () -> {
                            return userRepository.save(
                                    User.builder()
                                            .accountId(provider + "_" + accountId)
                                            .email(email)
                                            .nickname(
                                                    nickname != null
                                                            ? nickname
                                                            : provider + "_" + accountId)
                                            .ssoProvider(provider)
                                            .name(name)
                                            .phone(phone)
                                            .roles(new HashSet<>(Set.of(Role.GUEST)))
                                            .build());
                        });
    }

    private void cleanupUserData(Long userId) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        supporterRepository
                .findByUserId(userId)
                .ifPresent(
                        supporter -> {
                            integratedSearchRepository.deleteByDomainTypeAndDomainId(
                                    "SUPPORTER", supporter.getId());
                            if (supporter.getProfileImageUrl() != null) {
                                fileStorageService.deleteProfileImage(
                                        supporter.getProfileImageUrl());
                            }
                            if (supporter.getAttachments() != null) {
                                supporter
                                        .getAttachments()
                                        .forEach(
                                                attachment ->
                                                        fileStorageService.deleteExpertDocument(
                                                                attachment.getFileUrl()));
                            }

                            List<Post> privateMatePosts =
                                    postRepository.findAllByMateIdAndIsSharedFalse(
                                            supporter.getId());
                            deletePostsWithFiles(privateMatePosts);

                            postRepository.anonymizeMateReviews(supporter.getId());

                            supporterRepository.deleteAttachmentsByUserId(userId);
                            supporterRepository.deleteLanguagesByUserId(userId);
                            supporterRepository.deleteCategoryMapsByUserId(userId);
                            supporterRepository.deleteByUserIdDirectly(userId);
                        });

        if (user.getRoles().contains(Role.SUPPORTER)) {
            user.getRoles().remove(Role.SUPPORTER);
        }

        List<Route> userRoutes = routeRepository.findAllByUserId(userId);
        for (Route route : userRoutes) {
            integratedSearchRepository.deleteByDomainTypeAndDomainId("ROUTE", route.getId());
            List<String> allPaths = route.getAllImagePaths();
            for (String path : allPaths) {
                List<Post> privateRoutePosts =
                        postRepository.findAllByRouteIdAndIsSharedFalse(route.getId());
                deletePostsWithFiles(privateRoutePosts);
                postRepository.anonymizeRouteReviews(route.getId());
                try {
                    fileStorageService.deleteImage(path);
                } catch (Exception e) {
                    log.error("루트 이미지 삭제 중 오류 발생: path={}, message={}", path, e.getMessage());
                }
            }

            routeRepository.delete(route);
        }
    }

    private void deletePostsWithFiles(List<Post> posts) {
        if (posts == null || posts.isEmpty()) return;

        for (Post post : posts) {
            integratedSearchRepository.deleteByDomainTypeAndDomainId("POST", post.getId());
            if (post.getImagePaths() != null && !post.getImagePaths().isEmpty()) {
                fileStorageService.deleteImages(post.getImagePaths());
            }

            if (post.getVideoPaths() != null && !post.getVideoPaths().isEmpty()) {
                fileStorageService.deleteVideos(post.getVideoPaths());
            }
            postRepository.delete(post);
        }
    }

    /**
     * 타인 조회용 공개 프로필 정보(채팅 상대방 등)를 반환. 민감한 개인정보(이메일, 전화번호 등)는 제외.
     *
     * @param userId 조회할 사용자 ID
     * @return 닉네임과 프로필 이미지만 포함된 DTO
     */
    @Transactional(readOnly = true)
    public RsData<UserPublicProfileResponse> getUserPublicProfile(Long userId) {
        User user = findById(userId);

        String fullProfileUrl = null;
        if (user.getProfile() != null && !user.getProfile().isEmpty()) {
            fullProfileUrl = fileStorageService.getProfileImageUrl(user.getProfile());
        }

        String displayName = user.getNickname() != null ? user.getNickname() : user.getName();

        UserPublicProfileResponse response =
                UserPublicProfileResponse.builder()
                        .nickname(displayName)
                        .profileImageUrl(fullProfileUrl)
                        .build();

        return new RsData<>("200", "공개 프로필 정보를 조회했습니다.", response);
    }
}
