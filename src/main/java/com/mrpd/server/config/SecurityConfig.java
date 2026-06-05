package com.mrpd.server.config;

import com.mrpd.server.global.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정 클래스
 *
 * <p>보안 필터 체인과 비밀번호 인코더를 설정합니다.
 */
@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomOAuth2AuthenticationSuccessHandler customOAuth2AuthenticationSuccessHandler;
    private final CustomAuthorizationRequestResolver customAuthorizationRequestResolver;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;
    private final CustomUserDetailsService customUserDetailsService;

    /**
     * Spring Security 필터 체인을 설정합니다.
     *
     * <p>1. CSRF 보호 비활성화 (JWT 사용 시 불필요)<br>
     * 2. 모든 요청 허용 (JWT 필터에서 인증 처리)
     *
     * @param security HttpSecurity 객체
     * @return SecurityFilterChain
     * @throws Exception 설정 오류
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity security) throws Exception {
        security.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authz -> authz.anyRequest().permitAll())
                .oauth2Login(
                        oauth2Login ->
                                oauth2Login
                                        .userInfoEndpoint(
                                                userInfo ->
                                                        userInfo.userService(
                                                                customOAuth2UserService))
                                        .failureHandler(oAuth2AuthenticationFailureHandler)
                                        .successHandler(customOAuth2AuthenticationSuccessHandler)
                                        .authorizationEndpoint(
                                                authorizationEndpoint ->
                                                        authorizationEndpoint
                                                                .authorizationRequestResolver(
                                                                        customAuthorizationRequestResolver)))
                .rememberMe(
                        remember ->
                                remember.key("mykot-remember-me-key")
                                        .userDetailsService(customUserDetailsService)
                                        .tokenValiditySeconds(60 * 60 * 24 * 1095)
                                        .alwaysRemember(true));
        return security.build();
    }

    /**
     * 비밀번호 인코더를 빈으로 등록합니다.
     *
     * <p>SHA256 해시 알고리즘을 사용하여 비밀번호를 암호화합니다.
     *
     * @return Sha256PasswordEncoder 인스턴스
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new Sha256PasswordEncoder();
    }
}


