package com.mrpd.server.global.security.oauth;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class AppleTokenParser {
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, String> parseAppleIdToken(String idToken) {
        try {

            String headerJson = new String(Base64.getUrlDecoder().decode(idToken.split("\\.")[0]));
            Map<String, String> header = objectMapper.readValue(headerJson, Map.class);
            String kid = header.get("kid");

            ApplePublicKeyResponse response =
                    restTemplate.getForObject(
                            "https://appleid.apple.com/auth/keys", ApplePublicKeyResponse.class);

            ApplePublicKeyResponse.Key appleKey =
                    response.getKeys().stream()
                            .filter(key -> key.getKid().equals(kid))
                            .findFirst()
                            .orElseThrow(() -> new RuntimeException("일치하는 애플 공개키를 찾을 수 없습니다."));

            PublicKey publicKey = generatePublicKey(appleKey);
            Claims claims =
                    Jwts.parserBuilder()
                            .setSigningKey(publicKey)
                            .build()
                            .parseClaimsJws(idToken)
                            .getBody();

            return Map.of(
                    "sub", claims.getSubject(),
                    "email", claims.get("email", String.class));
        } catch (Exception e) {
            throw new RuntimeException("애플 토큰 검증 및 파싱 실패: " + e.getMessage());
        }
    }

    private PublicKey generatePublicKey(ApplePublicKeyResponse.Key key) throws Exception {
        byte[] nBytes = Base64.getUrlDecoder().decode(key.getN());
        byte[] eBytes = Base64.getUrlDecoder().decode(key.getE());

        RSAPublicKeySpec publicKeySpec =
                new RSAPublicKeySpec(new BigInteger(1, nBytes), new BigInteger(1, eBytes));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(publicKeySpec);
    }
}

/** 💡 DTO 구조 정리 */
@Getter
@Setter
class ApplePublicKeyResponse {
    private List<Key> keys;

    @Getter
    @Setter
    public static class Key {
        private String kty;
        private String kid;
        private String use;
        private String alg;
        private String n;
        private String e;
    }
}
