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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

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

        log.info("\n=================================여기\n");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info(
                "\n[Before 어쩌구] method={}, uri={}, auth={}, authorities={}",
                request.getMethod(),
                request.getRequestURI(),
                auth == null ? null : auth.getClass().getSimpleName(),
                auth == null ? null : auth.getAuthorities());
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestURI = request.getRequestURI();

        if (requestURI.equals("/api/v1/users/login") || requestURI.equals("/api/v1/users/signup")) {
            filterChain.doFilter(request, response);
            return;
        }

        String method = request.getMethod();
        String accessToken = _getAccessToken(request);
        log.info("\n accessToken : {}\n", accessToken);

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

        String platform = request.getHeader("X-Client-Platform");
        if (!StringUtils.hasText(platform)) platform = "web";

        String clientRefreshToken = request.getHeader("Refresh-Token");
        if (!StringUtils.hasText(clientRefreshToken)) {
            clientRefreshToken = _getCookie(request, "refreshToken");
        }

        String targetToken = accessToken;

        if (accessToken.isBlank()
                || !authService.validationToken(accessToken)
                || authService.isTokenExpiringSoon(accessToken)) {
            log.info(
                    "\n authService.validationToken(accessToken) {}\n",
                    authService.validationToken(accessToken));
            log.info(
                    "\n authService.isTokenExpiringSoon(accessToken)) {}\n",
                    authService.isTokenExpiringSoon(accessToken));

            if (StringUtils.hasText(clientRefreshToken)) {
                try {
                    User user = userRepository.findByAppRefreshToken(clientRefreshToken).orElse(null);
                   /*         "app".equals(platform)
                                    ? userRepository
                                            .findByAppRefreshToken(clientRefreshToken)
                                            .orElse(null)
                                    : userRepository
                                            .findByWebRefreshToken(clientRefreshToken)
                                            .orElse(null);*/

                    log.info("\n clientRefreshToken : {}\n", clientRefreshToken);
                    log.info(
                            "\n userRepository.findByAppRefreshToken(clientRefreshToken) {}\n",
                            userRepository.findByWebRefreshToken(clientRefreshToken));
                    if (user == null) {
                        log.info("\n 111111111111111111111 {}\n", request.getRequestURI());
                        // if (isPublic) {
                        //    log.info("\n 여기로 들어감 \n");
                        //    filterChain.doFilter(request, response);
                        //    return;
                        // }

                        if ("web".equals(platform)) {
                            tokenService.clearAuthCookies(response);

                            _sendErrorResponse(
                                    response,
                                    HttpServletResponse.SC_UNAUTHORIZED,
                                    "DUPLICATE_LOGIN",
                                    "다른 브라우저에서 로그인하여 로그아웃됩니다.");
                            return;
                        }
                        throw new BusinessLogicException(ExceptionCode.INVALID_TOKEN);
                    }

                    targetToken = tokenService.makeAuthCookies(user, response, true);

                    response.setHeader("Authorization", "Bearer " + targetToken);
                    response.setHeader("Refresh-Token", user.getRefreshTokenByPlatform(platform));
                    log.info("\n 2222222222222222222222 {}\n", request.getRequestURI());

                    log.info(
                            "사용자 {}의 세션이 필터에서 자동으로 연장되었습니다. (플랫폼: {})",
                            user.getAccountId(),
                            platform);

                    SecurityUser securityUser = authService.getUserFromAccessToken(targetToken);
                    SecurityContextHolder.getContext()
                            .setAuthentication(securityUser.getAuthentication());
                    response.setStatus(HttpServletResponse.SC_OK);
                    log.info("\n 3333333333333333333333333333 {}\n", request.getRequestURI());
                } catch (Exception e) {
                    log.warn("토큰 연장 실패: {}", e.getMessage());
                    targetToken = "";
                }
            }
        }

        log.info("\n 4444444444444444444444444 {}\n", request.getRequestURI());
        if (StringUtils.hasText(targetToken)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            log.info("\n 555555555555555 {}\n", request.getRequestURI());
            if (authService.validationToken(targetToken)) {
                try {
                    log.info("\n 66666666666666666 {}\n", request.getRequestURI());
                    SecurityUser securityUser = authService.getUserFromAccessToken(targetToken);

                    if ("web".equals(platform)) {
                        log.info("\n 777777777777777777 {}\n", request.getRequestURI());
                        User user =
                                userRepository
                                        .findByAccountId(securityUser.getUsername())
                                        .orElse(null);

                        if (user != null) {
                            log.info("\n 88888888888888888888 {}\n", request.getRequestURI());
                            String dbWebToken = user.getWebRefreshToken();
                            if (StringUtils.hasText(dbWebToken)
                                    && !dbWebToken.equals(clientRefreshToken)) {
                                log.warn("중복 로그인 즉시 감지 - 튕겨냄: {}", user.getAccountId());

                                if (isPublic) {
                                    log.info("\n 99999999999999999 {}\n", request.getRequestURI());
                                    filterChain.doFilter(request, response);
                                    return;
                                }

                                tokenService.clearAuthCookies(response);

                                _sendErrorResponse(
                                        response,
                                        HttpServletResponse.SC_UNAUTHORIZED,
                                        "DUPLICATE_LOGIN",
                                        "다른 브라우저에서 로그인하여 로그아웃됩니다.");
                                return;
                            }
                        }
                    }
                    log.info("\n 000000000000000000000000 {}\n", request.getRequestURI());

                    SecurityContextHolder.getContext()
                            .setAuthentication(securityUser.getAuthentication());
                    log.info("\n ......................... {}\n", request.getRequestURI());
                } catch (Exception e) {
                    log.error("인증 처리 중 오류: {}", e.getMessage());
                }
            }
        }
        /*
        if (SecurityContextHolder.getContext().getAuthentication() == null && !isPublic) {
            _sendErrorResponse(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "F-1",
                    "Invalid or expired session.");
            return;
        }*/

        filterChain.doFilter(request, response);
    }

    private String _getAccessToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        log.info("\n_getAccessToken : {} : {}\n", request.getRequestURI(), bearerToken);
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return _getCookie(request, "accessToken");
    }

    private void _sendErrorResponse(
            HttpServletResponse response, int status, String resultCode, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        String json =
                String.format("{\"resultCode\": \"%s\", \"msg\": \"%s\"}", resultCode, message);
        response.getWriter().write(json);
    }

    private boolean isPublicUri(String uri) {
        return uri.startsWith("/swagger-ui")
                || uri.startsWith("/v3/api-docs")
                || uri.contains("/users/check-id")
                || uri.contains("/users/check-nickname")
                || uri.contains("/users/find-account-id")
                || uri.contains("/users/check-email")
                || uri.contains("/users/refresh")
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
        log.info("\n_getAccessToken : {} : ", request.getRequestURI());
        if (cookies == null) return "";
        String ret =
                Arrays.stream(cookies)
                        .filter(cookie -> cookie.getName().equals(name))
                        .findFirst()
                        .map(Cookie::getValue)
                        .orElse("");
        log.info("{} ", request.getRequestURI());
        return ret;
    }
}
