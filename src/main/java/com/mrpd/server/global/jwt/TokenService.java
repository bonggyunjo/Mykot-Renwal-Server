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

    // 🌟 1. 기존 메서드: 일반 로그인용 (헤더에서 플랫폼을 자동 추출해서 아래 새 메서드를 호출)
    public String makeAuthCookies(User user, HttpServletResponse response, boolean isKeepLogin) {
        String platform = getPlatformFromRequest();
        return makeAuthCookies(user, response, isKeepLogin, platform);
    }

    // 🌟 2. 새 메서드: 소셜 로그인용 (외부에서 명시적으로 플랫폼 문자열을 주입받음)
    public String makeAuthCookies(
            User user, HttpServletResponse response, boolean isKeepLogin, String platform) {
        String accessToken = jwtProvider.genAccessToken(user);

        // 주입받은 플랫폼("app" 또는 "web")에 맞는 Refresh Token 가져오기
        String refreshToken = user.getRefreshTokenByPlatform(platform);

        // 토큰이 없거나 만료 임박 시 새로 발급 후 플랫폼별 필드에 저장
        if (refreshToken == null
                || jwtProvider.getRemainingSeconds(refreshToken) < 60 * 60 * 24 * 7) {
            refreshToken = jwtProvider.genRefreshToken(user);
            user.setRefreshTokenByPlatform(platform, refreshToken);
            userRepository.save(user);
        }

        // 이하 클라이언트에게 쿠키와 헤더를 구워주는 로직은 플랫폼에 상관없이 "refreshToken"으로 동일하게 처리
        setCookie(response, "accessToken", accessToken, 3600);
        int refreshTokenMaxAge = isKeepLogin ? 60 * 60 * 24 * 1095 : -1;
        setCookie(response, "refreshToken", refreshToken, refreshTokenMaxAge);
        setCookie(response, "isAuthenticated", "true", refreshTokenMaxAge);

        response.setHeader("Authorization", "Bearer " + accessToken);
        response.setHeader("Refresh-Token", refreshToken);

        return accessToken;
    }

    public String[] makeAuthCookiesArray(
            User user, HttpServletResponse response, boolean isKeepLogin) {
        String platform = getPlatformFromRequest();
        return makeAuthCookiesArray(user, response, isKeepLogin, platform);
    }

    public String[] makeAuthCookiesArray(
            User user, HttpServletResponse response, boolean isKeepLogin, String platform) {
        String accessToken = jwtProvider.genAccessToken(user);

        // 주입받은 플랫폼("app" 또는 "web")에 맞는 Refresh Token 가져오기
        String refreshToken = user.getRefreshTokenByPlatform(platform);

        // 토큰이 없거나 만료 임박 시 새로 발급 후 플랫폼별 필드에 저장
        if (refreshToken == null
                || jwtProvider.getRemainingSeconds(refreshToken) < 60 * 60 * 24 * 7) {
            refreshToken = jwtProvider.genRefreshToken(user);
            user.setRefreshTokenByPlatform(platform, refreshToken);
            userRepository.save(user);
        }

        // 이하 클라이언트에게 쿠키와 헤더를 구워주는 로직은 플랫폼에 상관없이 "refreshToken"으로 동일하게 처리
        setCookie(response, "accessToken", accessToken, 3600);
        int refreshTokenMaxAge = isKeepLogin ? 60 * 60 * 24 * 1095 : -1;
        setCookie(response, "refreshToken", refreshToken, refreshTokenMaxAge);
        setCookie(response, "isAuthenticated", "true", refreshTokenMaxAge);

        response.setHeader("Authorization", "Bearer " + accessToken);
        response.setHeader("Refresh-Token", refreshToken);

        return new String[] {accessToken, refreshToken};
    }

    // 🌟 플랫폼 확인용 헬퍼 메서드 유지
    private String getPlatformFromRequest() {
        String platform =
                httpServletRequest.getHeader("user-agent").toLowerCase().contains("mykotapp")
                        ? "app"
                        : "web";
        return StringUtils.hasText(platform) ? platform.toLowerCase() : "web";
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
                        .secure(true)
                        .httpOnly(false)
                        .sameSite("None")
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
                        .secure(true)
                        .httpOnly(false)
                        .sameSite("None")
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
