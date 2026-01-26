package com.mrpd.server.global.security.oauth;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AppleTokenParser {
    private final ObjectMapper objectMapper;

    /**
     * id_token의 페이로드를 디코딩하여 유저 정보를 추출합니다.
     */
    public Map<String, String> parseAppleIdToken(String idToken) {
        try {
            String[] chunks = idToken.split("\\.");
            Base64.Decoder decoder = Base64.getUrlDecoder();
            String payload = new String(decoder.decode(chunks[1]));

            Map<String, String> attributes = objectMapper.readValue(payload, Map.class);

            return Map.of(
                    "sub", attributes.get("sub"),
                    "email", attributes.get("email")
            );
        } catch (Exception e) {
            throw new RuntimeException("애플 토큰 파싱 실패");
        }
    }
}
