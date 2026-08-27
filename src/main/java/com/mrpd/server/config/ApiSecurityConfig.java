package com.mrpd.server.config;

import com.mrpd.server.global.security.JwtAuthorizationFilter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * API 보안 설정 클래스
 *
 * <p>API 엔드포인트에 대한 보안 정책을 정의합니다.
 *
 * <p>주요 기능:
 *
 * <ul>
 *   <li>JWT 인증 필터 적용
 *   <li>API 엔드포인트별 권한 부여
 *   <li>CORS 설정
 *   <li>세션 관리 비활성화 (Stateless)
 * </ul>
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class ApiSecurityConfig {

    private final JwtAuthorizationFilter jwtAuthorizationFilter;

    /**
     * API 보안 필터 체인을 설정합니다.
     *
     * <p>1. /api/** 경로에만 적용되는 보안 정책 설정<br>
     * 2. 특정 엔드포인트에 대한 권한 제어<br>
     * 3. CSRF 비활성화 (JWT 사용)<br>
     * 4. HTTP Basic 인증 비활성화<br>
     * 5. CORS 설정 활성화<br>
     * 6. Form Login 비활성화<br>
     * 7. 세션 관리 비활성화 (Stateless 인증)<br>
     * 8. JWT 인증 필터 추가
     *
     * @param http HttpSecurity 객체
     * @return SecurityFilterChain
     * @throws Exception 설정 오류
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apifilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                .authorizeHttpRequests(
                        authorizeRequests ->
                                authorizeRequests
                                        .requestMatchers(
                                                "/v3/api-docs/**",
                                                "/swagger-ui/**",
                                                "/swagger-ui.html")
                                        .permitAll()
                                        // 구인 정보
                                        .requestMatchers(HttpMethod.GET, "/api/*/job-offer/*")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.PUT, "/api/*/job-offer/*")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.DELETE, "/api/*/job-offer/*")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.GET, "/api/*/job-offer")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/job-offer")
                                        .hasAnyRole("USER", "ADMIN")

                                        // 전문가
                                        .requestMatchers(HttpMethod.GET, "/api/*/expert")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/expert")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.GET, "/api/*/expert/*")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.PUT, "/api/*/expert/*")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.DELETE, "/api/*/expert/*")
                                        .hasAnyRole("USER", "ADMIN")

                                        // 서포터즈
                                        .requestMatchers(HttpMethod.GET, "/api/*/supporters/my")
                                        .authenticated()
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/api/*/supporters/license/auth-request")
                                        .authenticated()
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/api/*/supporters/license/auth-confirm")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.POST, "/api/*/supporters/apply")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.PATCH, "/api/*/supporters/my")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.DELETE, "/api/*/supporters/*")
                                        .authenticated()
                                        .requestMatchers("/api/*/admin/supporters/**")
                                        .hasRole("ADMIN")
                                        .requestMatchers(
                                                HttpMethod.DELETE, "/api/v1/supporters/*/admin")
                                        .hasRole("ADMIN")
                                        .requestMatchers(HttpMethod.GET, "/api/*/supporters/**")
                                        .permitAll()

                                        // 게시글
                                        .requestMatchers(HttpMethod.GET, "/api/*/post/me")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.GET, "/api/*/post/comment/me")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.GET, "/api/*/post/like/me")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.GET, "/api/*/post/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.PUT, "/api/*/post/*")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.DELETE, "/api/*/post/*")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.POST, "/api/*/post")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.GET, "/api/*/post")
                                        .permitAll()
                                        .requestMatchers("/api/*/firebase/**")
                                        .authenticated()

                                        // 베네핏 파트너
                                        .requestMatchers(HttpMethod.GET, "/api/*/friends/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.PUT, "/api/*/friends/**")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.DELETE, "/api/*/friends/**")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.GET, "/api/*/friends")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/friends")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.POST, "/api/*/friends/**")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(
                                                HttpMethod.DELETE, "/api/v1/friends/*/admin")
                                        .hasRole("ADMIN")

                                        // 게시글 댓글
                                        .requestMatchers(HttpMethod.PUT, "/api/*/post/*/comment")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.DELETE, "/api/*/post/*/comment")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.GET, "/api/*/post/*/comment")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/post/*/comment")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(
                                                HttpMethod.GET, "/api/*/post/*/comment/top3")
                                        .permitAll()

                                        // 게시글 좋아요
                                        .requestMatchers(HttpMethod.POST, "/api/*/post/*/like")
                                        .hasAnyRole("USER", "ADMIN")

                                        // 팝업 광고
                                        .requestMatchers(HttpMethod.GET, "/api/*/popups/active")
                                        .permitAll()
                                        .requestMatchers("/api/*/admin/popups/**")
                                        .hasRole("ADMIN")

                                        // 파일
                                        .requestMatchers(HttpMethod.GET, "/api/v1/files/**")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET, "/api/*/files/videos/*/*/*")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET, "/api/*/files/images/*/*/*")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/*/files/expert-documents/*/*/*")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET, "/api/*/files/user/profile/*")
                                        .permitAll()

                                        // 북마크
                                        .requestMatchers(HttpMethod.POST, "/api/*/post/*/bookmark")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(
                                                HttpMethod.POST, "/api/*/routes/*/bookmark")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(
                                                HttpMethod.POST, "/api/*/supporters/*/bookmark")
                                        .hasAnyRole("USER", "ADMIN")

                                        // 알림 (일반 유저 및 관리자 모두 접근 가능)
                                        .requestMatchers("/api/*/notifications/**")
                                        .authenticated()

                                        // 관리자 기능 (ADMIN 권한 필수)
                                        .requestMatchers("/api/v1/admin/data/posts/*/delete")
                                        .hasRole("ADMIN")
                                        .requestMatchers("/api/v1/admin/data/fetch")
                                        .hasRole("ADMIN")
                                        .requestMatchers("/api/*/admin/**")
                                        .hasRole("ADMIN")

                                        // 유저 관리
                                        .requestMatchers("/api/*/auth/apple/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/users/signup")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/users/login")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/users/logout")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.POST, "/api/*/users/find-account-id")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/*/users/me")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.POST, "/api/*/users/heartbeat")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.PATCH, "/api/*/users/password")
                                        .authenticated()
                                        .requestMatchers(
                                                HttpMethod.GET, "/api/*/users/check-nickname")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/*/users/check-id")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/*/users/check-email")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/visits")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.DELETE, "/api/*/users/me")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.GET, "/api/*/users/me/stats")
                                        .authenticated()
                                        .requestMatchers(
                                                HttpMethod.POST, "/api/*/users/extend-session")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.PATCH, "/api/*/users/*")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.GET, "/api/*/users/*/profile")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/v1/users/refresh")
                                        .permitAll()

                                        // 이메일 인증
                                        .requestMatchers(
                                                HttpMethod.POST, "/api/*/auth/request-code")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/auth/verify-code")
                                        .permitAll()

                                        // 번역 API
                                        .requestMatchers(HttpMethod.POST, "/api/*/translation")
                                        .permitAll()

                                        // 패스워드 재설정
                                        .requestMatchers(
                                                HttpMethod.POST, "/api/*/password/reset/confirm")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/password/reset")
                                        .permitAll()

                                        // 로컬 루트
                                        .requestMatchers(HttpMethod.GET, "/api/*/routes/my-drafts")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.GET, "/api/*/routes")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/*/routes/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/routes/**")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.POST, "/api/*/routes")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(HttpMethod.PUT, "/api/*/routes/**")
                                        .hasAnyRole("USER", "ADMIN")
                                        .requestMatchers(
                                                HttpMethod.DELETE, "/api/v1/routes/*/admin")
                                        .hasRole("ADMIN")
                                        .requestMatchers(HttpMethod.DELETE, "/api/*/routes/**")
                                        .authenticated()

                                        // 관광 정보
                                        .requestMatchers(HttpMethod.GET, "/api/*/tour/foods")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/*/tour/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/*/tour/**")
                                        .hasAnyRole("USER", "ADMIN")

                                        // 결제
                                        .requestMatchers("/api/*/payment/generate-url")
                                        .authenticated()
                                        .requestMatchers("/api/*/payment/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/*/search/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/*/reservations/**")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.POST, "/api/*/reservations/**")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.PATCH, "/api/*/reservations/**")
                                        .authenticated()
                                        .requestMatchers("/api/*/admin/**")
                                        .hasRole("ADMIN")
                                        .requestMatchers("/api/*/admin/data/**")
                                        .hasRole("ADMIN")
                                        .anyRequest()
                                        .authenticated())
                .csrf(csrf -> csrf.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .cors(cors -> cors.configurationSource(configurationSource()))
                .formLogin(formLogin -> formLogin.disable())
                .sessionManagement(sessionManagement -> sessionManagement.disable())
                .addFilterBefore(
                        jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * CORS 설정을 생성합니다.
     *
     * <p>모든 Origin, Header, Method를 허용하며 인증 정보(Credentials)를 포함한 요청을 허용합니다.
     *
     * <p>설정 항목:
     *
     * <ul>
     *   <li>Allowed Origins: 빈 리스트 (모든 도메인 허용 - 필요한 경우 특정 도메인 추가 권장)
     *   <li>Allowed Headers: 모든 헤더 허용
     *   <li>Allowed Methods: 모든 HTTP 메서드 허용 (GET, POST, PUT, DELETE 등)
     *   <li>Allow Credentials: true (쿠키, 인증 헤더 전송 허용)
     * </ul>
     *
     * <p><b>보안 고려사항:</b>
     *
     * <p>프로덕션 환경에서는 allowedOrigins에 허용할 도메인을 명시적으로 지정하는 것을 권장합니다.
     *
     * @return CORS 설정 객체
     */
    public CorsConfigurationSource configurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
                List.of(
                        "http://localhost:5173",
                        "https://mykot.kr",
                        "http://localhost",
                        "https://localhost",
                        "http://10.0.2.2",
                        "https://www.mykot.kr",
                        "https://appleid.apple.com",
                        "capacitor://localhost",
                        "mykot://login-callback",
                        "https://exostosed-rex-semicommercially.ngrok-free.dev"));

        config.setAllowedOriginPatterns(List.of("*"));

        // 모든 헤더 허용
        config.addAllowedHeader("*");
        // 모든 HTTP 메서드 허용
        config.addAllowedMethod("*");
        // 인증 정보(Cookies, Authorization 헤더 등) 전송 허용
        config.setAllowCredentials(true);

        config.addExposedHeader("Authorization");
        config.addExposedHeader("Refresh-Token");

        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
