package com.mrpd.server.global.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CustomAuthorizationRequestResolver implements OAuth2AuthorizationRequestResolver {

    private final DefaultOAuth2AuthorizationRequestResolver defaultResolver;

    /**
     * OAuth2 인증 요청 리졸버 생성자
     *
     * @param clientRegistrationRepository OAuth2 클라이언트 등록 정보를 관리하는 리포지토리
     */
    public CustomAuthorizationRequestResolver(
            ClientRegistrationRepository clientRegistrationRepository) {
        this.defaultResolver =
                new DefaultOAuth2AuthorizationRequestResolver(
                        clientRegistrationRepository, "/oauth2/authorization");
    }

    /**
     * HTTP 요청에서 OAuth2 인증 요청을 해석하고 커스터마이징합니다.
     *
     * @param request HTTP 요청 객체
     * @return 커스터마이징된 OAuth2 인증 요청 객체
     */
    @Override
    public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
        log.info("resolve(HttpServletRequest) called: URI={}", request.getRequestURI());
        OAuth2AuthorizationRequest authorizationRequest = defaultResolver.resolve(request);
        return customizeAuthorizationRequest(authorizationRequest, request);
    }

    /**
     * 특정 클라이언트 등록 ID를 사용하여 OAuth2 인증 요청을 해석하고 커스터마이징합니다.
     *
     * @param request HTTP 요청 객체
     * @param clientRegistrationId OAuth2 클라이언트 등록 ID (예: "kakao", "google")
     * @return 커스터마이징된 OAuth2 인증 요청 객체
     */
    @Override
    public OAuth2AuthorizationRequest resolve(
            HttpServletRequest request, String clientRegistrationId) {
        log.info(
                "resolve(HttpServletRequest, String) called: URI={}, clientRegistrationId={}",
                request.getRequestURI(),
                clientRegistrationId);
        OAuth2AuthorizationRequest authorizationRequest =
                defaultResolver.resolve(request, clientRegistrationId);
        return customizeAuthorizationRequest(authorizationRequest, request);
    }

    /**
     * OAuth2 인증 요청에 리다이렉트 URL을 추가하여 커스터마이징합니다. 리다이렉트 URL은 state 파라미터와 additionalParameters에 저장됩니다.
     *
     * @param authorizationRequest 기본 OAuth2 인증 요청 객체
     * @param request HTTP 요청 객체 (redirectUrl 파라미터 포함)
     * @return 리다이렉트 URL이 포함된 커스터마이징된 OAuth2 인증 요청 객체
     */
    private OAuth2AuthorizationRequest customizeAuthorizationRequest(
            OAuth2AuthorizationRequest authorizationRequest, HttpServletRequest request) {

        log.info(request.getMethod() + " " + request.getRequestURI());

        if (authorizationRequest == null || request == null) {
            return null;
        }

        String redirectUrl = request.getParameter("redirectUrl");
        Map<String, Object> additionalParameters =
                new HashMap<>(authorizationRequest.getAdditionalParameters());

        if (redirectUrl != null && !redirectUrl.isEmpty()) {
            additionalParameters.put("redirectUrl", redirectUrl);
        }

        String state =
                redirectUrl != null && !redirectUrl.isEmpty()
                        ? redirectUrl
                        : authorizationRequest.getState();

        // 카카오 로그인의 경우 무조건 동의 화면이 뜨도록 강제 (prompt=consent)
        if (authorizationRequest.getAuthorizationUri() != null
                && authorizationRequest.getAuthorizationUri().contains("kakao")) {
            additionalParameters.put("prompt", "consent");
        }

        return OAuth2AuthorizationRequest.from(authorizationRequest)
                .additionalParameters(additionalParameters)
                .state(state)
                .build();
    }
}
