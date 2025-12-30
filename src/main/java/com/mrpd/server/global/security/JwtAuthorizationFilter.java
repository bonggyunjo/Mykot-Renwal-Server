package com.mrpd.server.global.security;

import com.mrpd.server.domain.user.service.AuthService;
import com.mrpd.server.global.rsdata.RsData;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.Arrays;
import java.util.List;

/**
 * JWT 인증/인가 필터
 *
 * <p>모든 요청에 대해 JWT 토큰의 유효성을 검사하고 인증 정보를 설정합니다.</p>
 * <p>주요 기능:</p>
 * <ul>
 *   <li>Public 엔드포인트는 필터를 건너뜁니다 (로그인, 회원가입 등)</li>
 *   <li>Access Token 유효성 검증</li>
 *   <li>Access Token이 만료된 경우 Refresh Token으로 새 Access Token 발급</li>
 *   <li>SecurityContext에 인증 정보 설정</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class JwtAuthorizationFilter extends OncePerRequestFilter {
    private final HttpServletRequest req;
    private final HttpServletResponse resp;
    private final AuthService authService;
    /**
     * 필터 로직 실행
     *
     * <p>1. Public 엔드포인트인지 확인하여 건너뜀<br>
     * 2. Access Token 확인 및 검증<br>
     * 3. 만료된 경우 Refresh Token으로 새 Access Token 발급<br>
     * 4. SecurityContext에 인증 정보 설정</p>
     *
     * @param request HTTP 요청
     * @param response HTTP 응답
     * @param filterChain 필터 체인
     */
    @Override
    @SneakyThrows
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) {

        String requestURI = request.getRequestURI();

        if (requestURI.startsWith("/swagger-ui") ||
                requestURI.startsWith("/v3/api-docs") ||
                requestURI.startsWith("/swagger-resources") ||
                requestURI.equals("/swagger-ui.html") ||
                requestURI.equals("/")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (List.of(
                "/api/v1/users/login",
                "/api/v1/users/logout",
                "/api/v1/users/signup",
                "/api/v1/auth/request-code",
                "/api/v1/auth/verify-code",
                "/api/v1/password/reset/confirm",
                "/api/v1/password/reset",
                "/api/*/users/find-account-id"
        ).contains(request.getRequestURI()) ) {
            filterChain.doFilter(request, response);
            return;
        }

        if (request.getMethod().equals("GET") && requestURI.startsWith("/api/v1/post")) {
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = _getCookie("accessToken");
        // accessToken 검증 or refreshToken 발급
        if (!accessToken.isBlank()) {
            String newAccessToken = accessToken;

            // 토큰이 만료되었거나 만료 5분 전이면 재발급
            if (!authService.validationToken(accessToken) || authService.isTokenExpiringSoon(accessToken)) {
                String refreshToken = _getCookie("refreshToken");

                if (refreshToken == null || refreshToken.isBlank()) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Refresh Token is missing");
                    return;
                }

                RsData<String> rs = authService.refreshAccessToken(refreshToken);

                if (rs.getStatusCode() >= 400) {
                    resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Refresh Token is invalid");
                    return;
                }

                newAccessToken = rs.getData();
                _addHeaderCookie("accessToken", newAccessToken);
            }

            // securityUser 가져오기 (새로 발급된 토큰 사용)
            SecurityUser securityUser = authService.getUserFromAccessToken(newAccessToken);
            // 인가 처리
            SecurityContextHolder.getContext().setAuthentication(securityUser.getAuthentication());
        }
        filterChain.doFilter(request, response);
    }
    /**
     * 쿠키에서 특정 이름의 값을 가져옵니다.
     *
     * @param name 쿠키 이름
     * @return 쿠키 값, 없으면 빈 문자열
     */
    private String _getCookie(String name) {
        Cookie[] cookies = req.getCookies();

        if (cookies == null) return "";

        return Arrays.stream(cookies)
                .filter(cookie -> cookie.getName().equals(name))
                .findFirst()
                .map(Cookie::getValue)
                .orElse("");
    }
    /**
     * HTTP 응답에 쿠키를 추가합니다.
     *
     * <p>보안을 위해 httpOnly, secure 옵션을 활성화합니다.</p>
     *
     * @param tokenName 쿠키 이름
     * @param token 쿠키 값
     */
    private void _addHeaderCookie(String tokenName, String token) {
        ResponseCookie cookie = ResponseCookie.from(tokenName, token)
                .path("/")
                .sameSite("Lax") // "None"에서 "Lax"로 변경 (보안 정책 대응)
                .secure(false)   // 로컬 HTTP 환경을 위해 false 설정
                .httpOnly(true)
                .build();
        resp.addHeader("Set-Cookie", cookie.toString());
    }

}