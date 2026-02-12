package com.mrpd.server.domain.user.service;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.jwt.JwtProvider;
import com.mrpd.server.global.jwt.TokenService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.SecurityUser;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사용자 인증 관련 비즈니스 로직을 처리하는 서비스 클래스입니다.
 *
 * <p>JWT 토큰의 유효성 검사, 재발급, 사용자 인증 정보 추출 등을 담당합니다.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;
    private final TokenService tokenService;

    /**
     * JWT 토큰의 유효성을 검사합니다.
     *
     * <p>1. 전달받은 토큰이 변조되었거나 만료되지 않았는지 검증합니다.
     *
     * @param token 요청으로 전달된 JWT 토큰
     * @return 유효하면 true, 그렇지 않으면 false
     */
    public boolean validationToken(String token) {
        return jwtProvider.verify(token);
    }

    /**
     * Refresh Token을 이용해 새로운 Access Token을 발급합니다.
     *
     * <p>1. 전달받은 refreshToken으로 유저 정보를 조회합니다.<br>
     * 2. 유효한 토큰이면 새로운 accessToken을 생성합니다.
     *
     * @param refreshToken 클라이언트에서 전달받은 Refresh Token
     * @return 새로운 Access Token을 포함한 {@link RsData} 객체
     * @throws BusinessLogicException 유효하지 않은 토큰일 경우 발생
     */
    public RsData<String> refreshAccessToken(String refreshToken) {
        log.info("Refresh Token: " + refreshToken);
        User user =
                userRepository
                        .findByRefreshToken(refreshToken)
                        .orElseThrow(() -> new BusinessLogicException(ExceptionCode.INVALID_TOKEN));

        String accessToken = jwtProvider.genAccessToken(user);

        return new RsData<>("200", "토큰 갱신에 성공하였습니다.", accessToken);
    }

    /**
     * Access Token으로부터 사용자 인증 정보를 추출합니다.
     *
     * <p>1. AccessToken에서 Claims 정보를 파싱합니다.<br>
     * 2. 사용자 ID, 이메일, 권한 등을 추출합니다.<br>
     * 3. 해당 정보를 기반으로 {@link SecurityUser} 객체를 생성합니다.
     *
     * @param accessToken 클라이언트의 Access Token
     * @return 인증된 사용자 정보가 담긴 {@link SecurityUser} 객체
     */
    public SecurityUser getUserFromAccessToken(String accessToken) {
        Map<String, Object> payloadBody = jwtProvider.getClaims(accessToken);

        long id = Long.parseLong(payloadBody.get("id").toString());
        String username = payloadBody.get("username").toString();
        String email = payloadBody.get("email").toString();

        String provider =
                payloadBody.get("provider") != null
                        ? payloadBody.get("provider").toString()
                        : "EMAIL";

        List<String> roles = (List<String>) payloadBody.get("roles");

        List<GrantedAuthority> authorities =
                roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(java.util.stream.Collectors.toList());

        return new SecurityUser(id, email, username, "", provider, authorities);
    }

    /**
     * Access Token이 만료 5분 전인지 확인합니다.
     *
     * <p>토큰이 유효하고 만료까지 5분(300초) 이내에 남아있으면 true를 반환합니다.
     *
     * @param accessToken 확인할 Access Token
     * @return 만료 5분 전이면 true, 그렇지 않으면 false
     */
    public boolean isTokenExpiringSoon(String accessToken) {
        if (!validationToken(accessToken)) {
            return false; // 이미 만료되었거나 유효하지 않음
        }

        long remainingSeconds = jwtProvider.getRemainingSeconds(accessToken);
        // 5분 = 300초 이내에 만료되면 true
        return remainingSeconds > 0 && remainingSeconds <= 300;
    }

    @Transactional
    public void extendUserSession(Long userId, HttpServletResponse response) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        tokenService.extendSessionIfNecessary(user, response);
    }
}
