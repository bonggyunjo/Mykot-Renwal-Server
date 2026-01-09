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

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * JWT 인증/인가 필터
 * 수정한 포인트: 토큰이 없는 경우 401을 내뱉지 않고 SecurityConfig의 permitAll 설정을 따르도록 수정함.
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
        String method = request.getMethod();
        String accessToken = _getCookie("accessToken"); // 쿠키에서 토큰 먼저 확인

        // 1. 비로그인 허용 경로(Public)인지 확인
        boolean isResourceAccess = method.equals("GET") && (
                requestURI.startsWith("/api/v1/files") ||
                        requestURI.startsWith("/api/v1/friends") ||
                        requestURI.startsWith("/api/v1/post")
        );
        boolean isPublic = isPublicUri(requestURI) || isResourceAccess;

        // 2. 토큰이 아예 없는 경우
        if (accessToken.isBlank()) {
            if (isPublic) {
                // Public 경로라면 인증 정보 없이 통과 (비로그인 조회 허용)
                filterChain.doFilter(request, response);
                return;
            } else {
                // 인증이 필요한 경로인데 토큰이 없으면 차단
                _sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "No session found.");
                return;
            }
        }

        // 3. 토큰이 존재하는 경우 (Public 경로라도 인증 정보를 설정하기 위해 검증 진행)
        String targetToken = accessToken;

        // Access Token 만료 체크 및 재발급 로직 (기존과 동일)
        if (!authService.validationToken(accessToken) || authService.isTokenExpiringSoon(accessToken)) {
            String refreshToken = _getCookie("refreshToken");

            if (refreshToken.isBlank()) {
                if (isPublic) {
                    // 토큰 갱신 실패해도 Public 경로는 통과시켜줌
                    filterChain.doFilter(request, response);
                    return;
                }
                _sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "No Access Token found.");
                return;
            }

            RsData<String> rs = authService.refreshAccessToken(refreshToken);
            if (rs.getStatusCode() >= 400) {
                if (isPublic) {
                    filterChain.doFilter(request, response);
                    return;
                }
                _sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Session expired.");
                return;
            }

            targetToken = rs.getData();
            _addHeaderCookie("accessToken", targetToken);
        }

        // 4. SecurityContext에 유저 정보 설정 (이제 Public 경로에서도 유저 정보를 알 수 있음!)
        try {
            SecurityUser securityUser = authService.getUserFromAccessToken(targetToken);
            SecurityContextHolder.getContext().setAuthentication(securityUser.getAuthentication());
        } catch (Exception e) {
            if (!isPublic) {
                _sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid token.");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 에러 응답을 JSON 형식으로 즉시 반환합니다.
     */
    private void _sendErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        // 프론트엔드의 http.js 인터셉터가 읽을 수 있도록 JSON 구조 생성
        String json = String.format("{\"resultCode\": \"F-1\", \"msg\": \"%s\"}", message);
        response.getWriter().write(json);
    }

    /**
     * 필터를 거치지 않을 공개 URI 목록
     * [수정 포인트] 중복 확인 API들을 목록에 포함시켰습니다.
     */
    private boolean isPublicUri(String uri) {
        return uri.startsWith("/swagger-ui") ||
                uri.startsWith("/v3/api-docs") ||
                uri.contains("/users/check-id") ||
                uri.contains("/users/check-nickname") ||
                uri.contains("/users/check-email") ||
                uri.contains("/google-reviews") ||
                List.of("/api/v1/users/login", "/api/v1/users/signup", "/").contains(uri);
    }

    private String _getCookie(String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return "";
        return Arrays.stream(cookies)
                .filter(cookie -> cookie.getName().equals(name))
                .findFirst()
                .map(Cookie::getValue)
                .orElse("");
    }

    private void _addHeaderCookie(String tokenName, String token) {
        ResponseCookie cookie = ResponseCookie.from(tokenName, token)
                .path("/")
                .sameSite("Lax")
                .secure(false)
                .httpOnly(true)
                .maxAge(60 * 60)
                .build();
        resp.addHeader("Set-Cookie", cookie.toString());
    }
}