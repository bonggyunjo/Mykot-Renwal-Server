package com.mrpd.server.global.jwt;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.util.Ut;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * JWT 토큰 생성 및 검증을 담당하는 클래스
 *
 * <p>주요 기능:
 *
 * <ul>
 *   <li>Access Token 및 Refresh Token 생성
 *   <li>토큰 유효성 검증
 *   <li>토큰에서 Claims 정보 추출
 * </ul>
 */
@Component
@Slf4j
public class JwtProvider {
    @Value("${custom.jwt.secretKey}")
    private String secretKey;

    @Value("${custom.accessToken.expirationSeconds}")
    private int accessTokenExpiration;

    private SecretKey cachedSecretKey;

    /**
     * JWT 서명에 사용할 비밀 키를 반환합니다.
     *
     * <p>성능 향상을 위해 캐싱된 키를 재사용합니다.
     *
     * @return 비밀 키
     */
    public SecretKey getSecretKey() {
        if (cachedSecretKey == null) {
            cachedSecretKey = _getSecretKey();
        }
        return cachedSecretKey;
    }

    /**
     * 설정에서 비밀 키를 로드하여 SecretKey 객체를 생성합니다.
     *
     * @return 생성된 SecretKey 객체
     */
    private SecretKey _getSecretKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Access Token을 생성합니다.
     *
     * <p>설정 파일에서 지정한 유효기간을 사용합니다.
     *
     * @param user 사용자 정보
     * @return 생성된 Access Token
     */
    public String genAccessToken(User user) {
        return genToken(user, accessTokenExpiration);
    }

    /**
     * Refresh Token을 생성합니다.
     *
     * <p>한시간 동안 유효한 토큰을 생성합니다.
     *
     * @param user 사용자 정보
     * @return 생성된 Refresh Token
     */
    public String genRefreshToken(User user) {
        return genToken(user, 60 * 60 * 24 * 30);
    }

    /**
     * 지정된 유효기간을 가진 JWT 토큰을 생성합니다.
     *
     * <p>토큰에 사용자 ID, 닉네임, 이메일 정보를 Claims로 담습니다.
     *
     * @param user 사용자 정보
     * @param seconds 토큰 유효기간 (초 단위)
     * @return 생성된 JWT 토큰
     */
    public String genToken(User user, int seconds) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("username", user.getNickname());
        claims.put("email", user.getEmail());
        List<String> authorities =
                user.getRoles().stream().map(role -> "ROLE_" + role.name()).toList();
        claims.put("roles", authorities);
        claims.put("provider", user.getSsoProvider());
        long now = new Date().getTime();
        // Date accessTokenExpiresln = new Date(now + seconds * 1000);
        Date accessTokenExpiresln = new Date(now + (long) seconds * 1000);
        return Jwts.builder()
                .claim("body", Ut.json.toStr(claims))
                .setExpiration(accessTokenExpiresln)
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * JWT 토큰에서 Claims 정보를 추출합니다.
     *
     * <p>토큰의 body 필드에 저장된 JSON 문자열을 Map으로 변환하여 반환합니다.
     *
     * @param token JWT 토큰
     * @return Claims 정보를 담은 Map
     */
    public Map<String, Object> getClaims(String token) {
        String body =
                Jwts.parserBuilder()
                        .setSigningKey(getSecretKey())
                        .build()
                        .parseClaimsJws(token)
                        .getBody()
                        .get("body", String.class);
        return Ut.toMap(body);
    }

    /**
     * JWT 토큰의 유효성을 검증합니다.
     *
     * <p>토큰이 변조되지 않았고 만료되지 않았는지 확인합니다.
     *
     * @param token 검증할 JWT 토큰
     * @return 유효하면 true, 그렇지 않으면 false
     */
    public boolean verify(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSecretKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * JWT 토큰의 만료 시간을 추출합니다.
     *
     * @param token JWT 토큰
     * @return 만료 시간 (Date), 토큰이 유효하지 않으면 null
     */
    public Date getExpirationDate(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSecretKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * JWT 토큰이 만료되기까지 남은 시간(초)을 반환합니다.
     *
     * @param token JWT 토큰
     * @return 남은 시간(초), 토큰이 유효하지 않으면 -1
     */
    public long getRemainingSeconds(String token) {
        Date expiration = getExpirationDate(token);
        if (expiration == null) {
            return -1;
        }
        long remaining = (expiration.getTime() - new Date().getTime()) / 1000;
        log.info("토큰 남은 시간 : " + remaining);
        return remaining;
    }
}
