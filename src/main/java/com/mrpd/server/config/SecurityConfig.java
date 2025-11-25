package com.mrpd.server.config;

import com.mrpd.server.global.security.CustomAuthorizationRequestResolver;
import com.mrpd.server.global.security.CustomOAuth2AuthenticationSuccessHandler;
import com.mrpd.server.global.security.CustomOAuth2UserService;
import com.mrpd.server.global.security.Sha256PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정 클래스
 *
 * <p>보안 필터 체인과 비밀번호 인코더를 설정합니다.</p>
 */
@RequiredArgsConstructor
@Configuration // 이 클래스가 Spring의 설정 파일임을 나타냅니다.
@EnableWebSecurity // Spring Security를 활성화합니다.
public class SecurityConfig {

    private final CustomOAuth2AuthenticationSuccessHandler customOAuth2AuthenticationSuccessHandler;
    private final CustomAuthorizationRequestResolver customAuthorizationRequestResolver;
    private final CustomOAuth2UserService customOAuth2UserService;

    /**
     * Spring Security 필터 체인을 설정합니다.
     *
     * <p>1. CSRF 보호 비활성화 (JWT 사용 시 불필요)<br>
     * 2. 모든 요청 허용 (JWT 필터에서 인증 처리)</p>
     *
     * @param security HttpSecurity 객체
     * @return SecurityFilterChain
     * @throws Exception 설정 오류
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity security) throws Exception {
        security
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authz -> authz
                        .anyRequest().permitAll()  // 모든 요청 허용


                )
                .oauth2Login(
                        oauth2Login -> oauth2Login
                                .userInfoEndpoint(userInfo -> userInfo
                                        .userService(customOAuth2UserService) // ★ 이 부분이 핵심입니다.
                                )
                                .successHandler(customOAuth2AuthenticationSuccessHandler)
                                .authorizationEndpoint(
                                        authorizationEndpoint ->
                                                authorizationEndpoint
                                                        .authorizationRequestResolver(customAuthorizationRequestResolver)
                                )
                );
        return security.build();
    }

    /**
     * 비밀번호 인코더를 빈으로 등록합니다.
     *
     * <p>SHA256 해시 알고리즘을 사용하여 비밀번호를 암호화합니다.</p>
     *
     * @return Sha256PasswordEncoder 인스턴스
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new Sha256PasswordEncoder();
    }
}
