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

        String method = request.getMethod();

        // GET 요청이면서 프랜즈 API인 경우 Public으로 간주
        if (method.equals("GET") && requestURI.startsWith("/api/v1/friends")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (method.equals("GET") && requestURI.startsWith("/api/v1/files/images")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 1. Swagger 및 Public 엔드포인트 건너뛰기 로직 (기존과 동일)
        if (isPublicUri(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = _getCookie("accessToken");

        if (!accessToken.isBlank()) {
            String targetToken = accessToken;

            // Access Token 만료 체크 및 재발급 로직
            if (!authService.validationToken(accessToken) || authService.isTokenExpiringSoon(accessToken)) {
                String refreshToken = _getCookie("refreshToken");

                // 리프레시 토큰이 없으면 401 반환
                if (refreshToken.isBlank()) {
                    _sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "No Access Token found.");
                    return;
                }

                RsData<String> rs = authService.refreshAccessToken(refreshToken);

                // 리프레시 토큰도 만료되었거나 유효하지 않으면 401 반환
                if (rs.getStatusCode() >= 400) {
                    _sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Session expired. Please login again.");
                    return;
                }

                targetToken = rs.getData();
                _addHeaderCookie("accessToken", targetToken);
            }

            // SecurityContext 설정
            try {
                SecurityUser securityUser = authService.getUserFromAccessToken(targetToken);
                SecurityContextHolder.getContext().setAuthentication(securityUser.getAuthentication());
            } catch (Exception e) {
                // 토큰 파싱 에러 시에도 401 반환
                _sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid token.");
                return;
            }
        } else {
            _sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "No session found.");
            return;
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

    private boolean isPublicUri(String uri) {
        return uri.startsWith("/swagger-ui") || uri.startsWith("/v3/api-docs") ||
                List.of("/api/v1/users/login", "/api/v1/users/signup", "/").contains(uri);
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
                .maxAge(60 * 60)
                .build();
        resp.addHeader("Set-Cookie", cookie.toString());
    }
}