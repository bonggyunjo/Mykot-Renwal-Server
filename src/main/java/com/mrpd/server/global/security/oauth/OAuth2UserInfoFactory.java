package com.mrpd.server.global.security.oauth;

import java.util.Map;

public class OAuth2UserInfoFactory {
    /**
     * OAuth2 제공자(Provider)에 따라 적절한 OAuth2UserInfo 구현체를 생성하여 반환합니다.
     *
     * @param registrationId OAuth2 클라이언트 등록 ID (예: "kakao", "google")
     * @param attributes OAuth2 제공자로부터 받은 사용자 정보 속성 맵
     * @return 제공자별 OAuth2UserInfo 구현체 (KakaoOAuth2UserInfo 또는 GoogleOAuth2UserInfo)
     * @throws IllegalArgumentException 지원하지 않는 제공자인 경우
     */
    public static OAuth2UserInfo getOAuth2UserInfo(
            String registrationId, Map<String, Object> attributes) {
        switch (registrationId.toUpperCase()) {
            case "KAKAO":
                return new KakaoOAuth2UserInfo(attributes);
            case "GOOGLE":
                return new GoogleOAuth2UserInfo(attributes);
            default:
                throw new IllegalArgumentException("Unsupported provider: " + registrationId);
        }
    }
}
