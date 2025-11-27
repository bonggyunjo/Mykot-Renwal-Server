package com.mrpd.server.domain.user.service;


import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.user.dto.request.LoginRequest;
import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.request.UserUpdateRequest;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.mapper.UserMapper;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.jwt.TokenService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.util.Ut;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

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
    private final FileStorageService fileStorageService;

    @Transactional
    public RsData<?> createUser(UserCreateRequest request, MultipartFile profileImage){

        Optional<User> checkedUser = userRepository.findByAccountId(request.getAccountId());
        if (checkedUser.isPresent()) {
            throw new BusinessLogicException(ExceptionCode.USER_ALREADY_EXISTS);
        }

        User user = userMapper.toEntity(request);

        if (profileImage != null && !profileImage.isEmpty()) {
            String profilePath = fileStorageService.saveProfileImage(profileImage);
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
            userRepository.findByRefreshToken(refreshToken)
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
    public RsData<?> updateUser(Long userId, UserUpdateRequest request, MultipartFile profileImage) {
        User user = findById(userId);

        userMapper.updateUserFromRequest(request, user);

        if (profileImage != null && !profileImage.isEmpty()) {
            String profilePath = fileStorageService.saveProfileImage(profileImage);
            user.setProfile(profilePath);
        }

        User updatedUser = userRepository.save(user);

        return new RsData<>("200", "회원 정보가 수정되었습니다.", userMapper.toUserCreateDto(updatedUser));
    }

    public User findById(Long userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));
    }

}
