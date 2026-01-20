package com.mrpd.server.global.security;

import java.util.Collection;
import java.util.Map;
import lombok.Getter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.core.user.OAuth2User;

/**
 * Spring Security에서 사용하는 인증된 사용자 정보를 담는 클래스
 *
 * <p>Spring Security의 User와 OAuth2User를 모두 구현하여 일반 로그인과 SSO 로그인을 모두 지원합니다.
 */
@Getter
public class SecurityUser extends User implements OAuth2User {

    private final long id;
    private Map<String, Object> attributes;
    private final String email;
    private final String provider;

    /**
     * 일반 로그인 시 사용하는 생성자
     *
     * @param id 사용자 ID
     * @param email 사용자 이메일
     * @param username 사용자명
     * @param password 비밀번호 (보통 빈 문자열)
     * @param authorities 사용자 권한 목록
     */
    public SecurityUser(
            long id,
            String email,
            String username,
            String password,
            String provider,
            Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.id = id;
        this.email = email;
        this.provider = provider;
    }

    /**
     * SSO 로그인 시 사용하는 생성자
     *
     * @param id 사용자 ID
     * @param email 사용자 이메일
     * @param username 사용자명
     * @param password 비밀번호 (보통 빈 문자열)
     * @param authorities 사용자 권한 목록
     * @param attributes OAuth2 제공자로부터 받은 추가 정보 (attributes)
     */
    public SecurityUser(
            long id,
            String email,
            String username,
            String password,
            Collection<? extends GrantedAuthority> authorities,
            Map<String, Object> attributes,
            String provider) {
        super(username, password, authorities);
        this.id = id;
        this.email = email;
        this.attributes = attributes;
        this.provider = provider;
    }

    /**
     * Spring Security의 Authentication 객체를 반환합니다.
     *
     * <p>JWT 필터에서 SecurityContext에 인증 정보를 설정할 때 사용됩니다.
     *
     * @return Authentication 객체
     */
    public Authentication getAuthentication() {
        return new UsernamePasswordAuthenticationToken(
                this, this.getPassword(), this.getAuthorities());
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public String getName() {
        return String.valueOf(this.id);
    }
}
