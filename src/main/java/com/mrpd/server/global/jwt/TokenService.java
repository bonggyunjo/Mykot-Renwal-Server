package com.mrpd.server.global.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * JWT 토큰 관련 서비스 클래스
 *
 * <p>주요 기능:
 *
 * <ul>
 *   <li>인증 쿠키 생성 (Access Token, Refresh Token)
 *   <li>토큰에서 사용자 ID 추출
 *   <li>요청에서 토큰 추출 (Header, Cookie)
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final HttpServletRequest httpServletRequest;

    @Value("${custom.cookie.secure}")
    private boolean isSecure;

    public String makeAuthCookies(User user, HttpServletResponse response, boolean isKeepLogin) {
        String accessToken = jwtProvider.genAccessToken(user);
        String refreshToken = user.getRefreshToken();

        if (refreshToken == null
                || jwtProvider.getRemainingSeconds(refreshToken) < 60 * 60 * 24 * 7) {
            refreshToken = jwtProvider.genRefreshToken(user);
            user.setRefreshToken(refreshToken);
            userRepository.save(user);
        }

        setCookie(response, "accessToken", accessToken, 3600);
        int refreshTokenMaxAge = isKeepLogin ? 60 * 60 * 24 * 30 : -1;
        setCookie(response, "refreshToken", refreshToken, refreshTokenMaxAge);

        response.setHeader("Authorization", "Bearer " + accessToken);
        response.setHeader("Refresh-Token", refreshToken);

        return accessToken;
    }

    /**
     * HTTP 응답에 쿠키를 설정합니다. * @param response HTTP 응답 객체
     *
     * @param name 쿠키 이름
     * @param value 쿠키 값
     */
    public void setCookie(HttpServletResponse response, String name, String value, int maxAge) {
        ResponseCookie cookie =
                ResponseCookie.from(name, value)
                        .path("/")
                        .sameSite("Lax")
                        .secure(isSecure)
                        .httpOnly(true)
                        .maxAge(maxAge)
                        .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    public void clearAuthCookies(HttpServletResponse response) {
        deleteCookie(response, "accessToken");
        deleteCookie(response, "refreshToken");
    }

    private void deleteCookie(HttpServletResponse response, String name) {
        ResponseCookie cookie =
                ResponseCookie.from(name, "")
                        .path("/")
                        .sameSite("Lax")
                        .secure(isSecure)
                        .httpOnly(true)
                        .maxAge(0)
                        .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    public Long getIdFromToken() {
        String token = getTokenFromRequest();

        if (token == null) {
            throw new IllegalArgumentException("Token is missing");
        }

        if (!jwtProvider.verify(token)) {
            throw new IllegalArgumentException("Invalid or expired token");
        }

        Map<String, Object> claims = jwtProvider.getClaims(token);

        if (claims.containsKey("id")) {
            return Long.valueOf(String.valueOf(claims.get("id")));
        } else if (claims.containsKey("body")) {
            try {
                String bodyJson = (String) claims.get("body");
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> bodyMap = mapper.readValue(bodyJson, Map.class);
                return Long.valueOf(String.valueOf(bodyMap.get("id")));
            } catch (Exception e) {
                log.error("토큰 바디 파싱 실패: {}", e.getMessage());
                throw new IllegalArgumentException("Invalid token structure");
            }
        }

        throw new IllegalArgumentException("User ID not found in token");
    }

    private String getTokenFromRequest() {
        String authorization = httpServletRequest.getHeader("Authorization");
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }

        Cookie[] cookies = httpServletRequest.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refreshToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }
}
