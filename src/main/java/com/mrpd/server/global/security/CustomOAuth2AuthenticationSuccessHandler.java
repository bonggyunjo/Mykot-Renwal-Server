package com.mrpd.server.global.security;

import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.jwt.JwtProvider;
import com.mrpd.server.global.jwt.TokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2AuthenticationSuccessHandler
        extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final JwtProvider jwtProvider;
    private final HttpServletRequest httpServletRequest;

    @Value("${custom.site.frontUrl}")
    private String frontUrl;

    /**
     * OAuth2 인증 성공 시 호출되는 핸들러입니다. 인증된 사용자 정보를 DB에서 조회하고, JWT 토큰을 쿠키에 설정한 후 요청 파라미터의 state 값(리다이렉트
     * URL)으로 리다이렉트합니다.
     *
     * @param request HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @param authentication 인증된 사용자 정보를 담은 Authentication 객체
     * @throws IOException 리다이렉트 처리 중 I/O 오류 발생 시
     */
    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {

        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();

        boolean isApp = false;

        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("isApp".equals(cookie.getName()) && "true".equals(cookie.getValue())) {
                    isApp = true;
                    break;
                }
            }
        }

        // String targetBaseUrl = isApp ? "mykot://login-callback" : frontUrl + "/login-callback";
        // String targetBaseUrl = frontUrl + "/login-callback";
        String platform = httpServletRequest.getHeader("X-Client-Platform");
        platform = StringUtils.hasText(platform) ? platform.toLowerCase() : "web";

        String targetBaseUrl =
                platform.equals("app") ? "mykot://login-callback" : frontUrl + "/login-callback";
        String targetUrl;

        log.info("targetBaseUrl: " + targetBaseUrl);

        if (securityUser.getAttributes().get("error") != null) { // 예외 상황 시
            targetUrl =
                    UriComponentsBuilder.fromUriString(targetBaseUrl)
                            .queryParam("error", "EMAIL_ALREADY_EXISTS")
                            .build()
                            .toUriString();
        } else {
            User user =
                    userRepository
                            .findById(securityUser.getId())
                            .orElseThrow(
                                    () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

            // String accessToken = tokenService.makeAuthCookies(user, response, true);
            String[] Tokens = tokenService.makeAuthCookiesArray(user, response, true);
            String accessToken = Tokens[0];
            String refreshToken = Tokens[1];
            userRepository.save(user);

            String provider = securityUser.getProvider();
            boolean isNewUser = false;

            if (user.getRoles() != null && user.getRoles().contains(Role.GUEST)) {
                isNewUser = true;
            }
            Map<String, Object> properties =
                    (Map<String, Object>) securityUser.getAttributes().get("properties");
            String realNickname = properties != null ? (String) properties.get("nickname") : "";

            targetUrl =
                    UriComponentsBuilder.fromUriString(targetBaseUrl)
                            .queryParam("accessToken", accessToken)
                            .queryParam("refreshToken", refreshToken)
                            .queryParam("provider", provider)
                            .queryParam("isNewUser", isNewUser)
                            .queryParam("name", user.getName())
                            .queryParam("phone", user.getPhone())
                            .queryParam("nickname", realNickname)
                            .encode()
                            .build()
                            .toUriString();
        }

        log.info("targetUrl: " + targetUrl);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
