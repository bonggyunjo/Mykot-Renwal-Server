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
 * <li>Public 엔드포인트는 필터를 건너뜁니다 (로그인, 회원가입 등)</li>
 * <li>Access Token 유효성 검증</li>
 * <li>Access Token이 만료된 경우 Refresh Token으로 새 Access Token 발급</li>
 * <li>SecurityContext에 인증 정보 설정</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class JwtAuthorizationFilter extends OncePerRequestFilter {
    private final HttpServletRequest req;
    private final HttpServletResponse resp;
    private final AuthService authService;

    @Override
    @SneakyThrows
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) {

        String requestURI = request.getRequestURI();

        // 1. Swagger 및 문서화 관련 경로 건너뛰기
        if (requestURI.startsWith("/swagger-ui") ||
                requestURI.startsWith("/v3/api-docs") ||
                requestURI.startsWith("/swagger-resources") ||
                requestURI.equals("/swagger-ui.html") ||
                requestURI.equals("/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 명시적인 Public 엔드포인트 건너뛰기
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

        String accessToken = _getCookie("accessToken");

        // accessToken 검증 및 처리
        if (!accessToken.isBlank()) {
            String newAccessToken = accessToken;

            // 토큰이 만료되었거나 만료 5분 전이면 재발급 시도
            if (!authService.validationToken(accessToken) || authService.isTokenExpiringSoon(accessToken)) {
                String refreshToken = _getCookie("refreshToken");

                if (refreshToken == null || refreshToken.isBlank()) {
                    // 리프레시 토큰이 없으면 익명 사용자로 진행
                    filterChain.doFilter(request, response);
                    return;
                }

                RsData<String> rs = authService.refreshAccessToken(refreshToken);

                if (rs.getStatusCode() >= 400) {
                    // 리프레시 토큰도 유효하지 않으면 익명 사용자로 진행
                    filterChain.doFilter(request, response);
                    return;
                }

                newAccessToken = rs.getData();
                _addHeaderCookie("accessToken", newAccessToken);
            }

            // SecurityUser 생성 및 SecurityContext 설정
            try {
                SecurityUser securityUser = authService.getUserFromAccessToken(newAccessToken);
                SecurityContextHolder.getContext().setAuthentication(securityUser.getAuthentication());
            } catch (Exception e) {
                // 토큰 파싱 실패 시 예외를 발생시키지 않고 익명 사용자로 처리 (필터 체인 계속 진행)
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 쿠키에서 특정 이름의 값을 가져옵니다.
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
     */
    private void _addHeaderCookie(String tokenName, String token) {
        ResponseCookie cookie = ResponseCookie.from(tokenName, token)
                .path("/")
                .sameSite("Lax")
                .secure(false)
                .httpOnly(true)
                .build();
        resp.addHeader("Set-Cookie", cookie.toString());
    }
}