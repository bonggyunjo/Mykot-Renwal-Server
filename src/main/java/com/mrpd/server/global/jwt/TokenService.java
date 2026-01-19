package com.mrpd.server.global.jwt;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * JWT 토큰 관련 서비스 클래스
 *
 * <p>주요 기능:</p>
 * <ul>
 *   <li>인증 쿠키 생성 (Access Token, Refresh Token)</li>
 *   <li>토큰에서 사용자 ID 추출</li>
 *   <li>요청에서 토큰 추출 (Header, Cookie)</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class TokenService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final HttpServletResponse httpServletResponse;
    private final HttpServletRequest httpServletRequest;


    /**
     * 사용자 정보를 기반으로 Access Token과 Refresh Token을 생성하고 쿠키에 설정합니다.
     *
     * <p>1. Access Token과 Refresh Token 생성<br>
     * 2. 사용자 정보에 Refresh Token 저장<br>
     * 3. 쿠키에 토큰 설정</p>
     *
     * @param user 사용자 정보
     * @param response HTTP 응답 객체
     * @return 생성된 Access Token
     */
    public String makeAuthCookies(User user, HttpServletResponse response) {
        String accessToken = jwtProvider.genAccessToken(user);
        String refreshToken = jwtProvider.genRefreshToken(user);

        user.setRefreshToken(refreshToken);
//        userRepository.save(user);

        setCookie(response, "accessToken", accessToken);
        setCookie(response, "refreshToken", refreshToken); // refreshToken도 함께
        return accessToken;
    }

    /**
     * HTTP 응답에 쿠키를 설정합니다.
     *
     * <p>보안을 위해 httpOnly, secure 옵션을 활성화합니다.</p>
     *
     * @param response HTTP 응답 객체
     * @param name 쿠키 이름
     * @param value 쿠키 값
     */
    public void setCookie(HttpServletResponse response, String name, String value) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .path("/")
                .sameSite("Lax")
                .secure(false)
                .httpOnly(true)
                .maxAge(3600)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    /**
     * 인증 관련 쿠키를 즉시 만료시켜 로그아웃 상태로 전환합니다.
     *
     * @param response HTTP 응답 객체
     */
    public void clearAuthCookies(HttpServletResponse response) {
        deleteCookie(response, "accessToken");
        deleteCookie(response, "refreshToken");
    }

    private void deleteCookie(HttpServletResponse response, String name) {
        ResponseCookie cookie = ResponseCookie.from(name, "")
                .path("/")
                .sameSite("Lax")
                .secure(false)
                .httpOnly(true)
                .maxAge(0)       // 즉시 만료
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }


    /**
     * 요청에서 JWT 토큰을 가져와 사용자 ID를 추출합니다.
     *
     * <p>1. 요청에서 토큰 추출 (Authorization 헤더 또는 Cookie)<br>
     * 2. 토큰 유효성 검증<br>
     * 3. Claims에서 사용자 ID 추출</p>
     *
     * @return 사용자 ID
     * @throws IllegalArgumentException 토큰이 없거나 유효하지 않은 경우
     */
    public Long getIdFromToken() {
        String token = getTokenFromRequest();

        if (token == null) {
            throw new IllegalArgumentException("Token is missing");
        }

        if (!jwtProvider.verify(token)) {
            throw new IllegalArgumentException("Invalid or expired token");
        }

        Map<String, Object> claims = jwtProvider.getClaims(token);

        return Long.valueOf(String.valueOf(claims.get("id")));
    }

    /**
     * HTTP 요청에서 JWT 토큰을 추출합니다.
     *
     * <p>1. Authorization 헤더에서 Bearer 토큰 확인<br>
     * 2. 쿠키에서 accessToken 확인</p>
     *
     * @return JWT 토큰 문자열, 없으면 null
     */
    private String getTokenFromRequest() {
        String authorization = httpServletRequest.getHeader("Authorization");
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            return authorization.substring(7); // "Bearer " 뒤의 토큰 값 추출
        }

        //쿠키에 있는지 확인
        Cookie[] cookies = httpServletRequest.getCookies();
        if(cookies!=null){
            for(Cookie cookie : cookies){
                if("refreshToken".equals(cookie.getName())){
                    return cookie.getValue();
                }
            }
        }

        return null;
    }

    public void extendSessionIfNecessary(User user, HttpServletResponse response) {
        String refreshToken = getTokenFromRequest();

        if (refreshToken == null || !jwtProvider.verify(refreshToken)) return;

        long remainingSeconds = jwtProvider.getRemainingSeconds(refreshToken);

        if (remainingSeconds > 0 && remainingSeconds <= 1200) {
            String newAccessToken = jwtProvider.genAccessToken(user);
            String newRefreshToken = jwtProvider.genRefreshToken(user);

            user.setRefreshToken(newRefreshToken);
            userRepository.save(user);

            setCookie(response, "accessToken", newAccessToken);
            setCookie(response, "refreshToken", newRefreshToken);
        }
    }
}
