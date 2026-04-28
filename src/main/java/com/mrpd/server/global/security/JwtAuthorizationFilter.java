package com.mrpd.server.global.security;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.domain.user.service.AuthService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.jwt.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/** JWT 인증/인가 필터 수정한 포인트: 토큰이 없는 경우 401을 내뱉지 않고 SecurityConfig의 permitAll 설정을 따르도록 수정함. */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthorizationFilter extends OncePerRequestFilter {
    private final HttpServletRequest req;
    private final HttpServletResponse resp;
    private final AuthService authService;
    private final TokenService tokenService;
    private final UserRepository userRepository;

    @Override
    @SneakyThrows
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        String accessToken = _getAccessToken(request);

        boolean isResourceAccess =
                method.equals("GET")
                                && (requestURI.startsWith("/api/v1/files")
                                        || requestURI.startsWith("/api/v1/friends")
                                        || requestURI.startsWith("/api/v1/post")
                                        || requestURI.startsWith("/api/v1/routes")
                                        || requestURI.startsWith("/api/v1/tour")
                                        || requestURI.startsWith("/api/v1/supporters")
                                        || requestURI.startsWith("/api/v1/search"))
                        || requestURI.startsWith("/api/v1/popups");

        boolean isPublic = isPublicUri(requestURI) || isResourceAccess;

        String targetToken = accessToken;

        if (accessToken.isBlank()
                || !authService.validationToken(accessToken)
                || authService.isTokenExpiringSoon(accessToken)) {

            String refreshToken = request.getHeader("Refresh-Token");
            if (!StringUtils.hasText(refreshToken)) {
                refreshToken = _getCookie(request, "refreshToken");
            }

            if (StringUtils.hasText(refreshToken)) {
                try {
                    User user =
                            userRepository
                                    .findByRefreshToken(refreshToken)
                                    .orElseThrow(
                                            () ->
                                                    new BusinessLogicException(
                                                            ExceptionCode.INVALID_TOKEN));

                    targetToken = tokenService.makeAuthCookies(user, response, true);

                    response.setHeader("Authorization", "Bearer " + targetToken);
                    response.setHeader("Refresh-Token", user.getRefreshToken());

                    log.info("사용자 {}의 세션이 필터에서 자동으로 연장되었습니다.", user.getAccountId());

                    SecurityUser securityUser = authService.getUserFromAccessToken(targetToken);
                    SecurityContextHolder.getContext()
                            .setAuthentication(securityUser.getAuthentication());
                    response.setStatus(HttpServletResponse.SC_OK);
                } catch (Exception e) {
                    log.warn("토큰 연장 실패: {}", e.getMessage());
                    targetToken = "";
                }
            }
        }

        if (StringUtils.hasText(targetToken)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (authService.validationToken(targetToken)) {
                try {
                    SecurityUser securityUser = authService.getUserFromAccessToken(targetToken);
                    SecurityContextHolder.getContext()
                            .setAuthentication(securityUser.getAuthentication());
                } catch (Exception e) {
                    log.error("인증 처리 중 오류: {}", e.getMessage());
                }
            }
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null && !isPublic) {
            _sendErrorResponse(
                    response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired session.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String _getAccessToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return _getCookie(request, "accessToken");
    }

    /** 에러 응답을 JSON 형식으로 즉시 반환합니다. */
    private void _sendErrorResponse(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        String json = String.format("{\"resultCode\": \"F-1\", \"msg\": \"%s\"}", message);
        response.getWriter().write(json);
    }

    /** 필터를 거치지 않을 공개 URI 목록 [수정 포인트] 중복 확인 API들을 목록에 포함시켰습니다. */
    private boolean isPublicUri(String uri) {
        return uri.startsWith("/swagger-ui")
                || uri.startsWith("/v3/api-docs")
                || uri.contains("/users/check-id")
                || uri.contains("/users/check-nickname")
                || uri.contains("/users/find-account-id")
                || uri.contains("/users/check-email")
                || uri.startsWith("/api/v1/auth/")
                || uri.contains("/password")
                || uri.contains("/google-reviews")
                || uri.contains("/translation")
                || uri.contains("/api/v1/payment/")
                || uri.contains("/payment/")
                || List.of("/api/v1/users/login", "/api/v1/users/signup", "/").contains(uri);
    }

    private String _getCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return "";
        return Arrays.stream(cookies)
                .filter(cookie -> cookie.getName().equals(name))
                .findFirst()
                .map(Cookie::getValue)
                .orElse("");
    }

    private void _addHeaderCookie(String tokenName, String token) {
        ResponseCookie cookie =
                ResponseCookie.from(tokenName, token)
                        .path("/")
                        .sameSite("Lax")
                        .secure(false)
                        .httpOnly(true)
                        .maxAge(60 * 60)
                        .build();
        resp.addHeader("Set-Cookie", cookie.toString());
    }
}
