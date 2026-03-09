package com.mrpd.server.global.security.oauth;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;

public class KakaoOAuth2UserInfo extends OAuth2UserInfo {

    @Value("${custom.default.profile-url}")
    private String defaultProfileUrl;

    /**
     * 카카오 OAuth2 사용자 정보 생성자
     *
     * @param attributes 카카오로부터 받은 사용자 정보 속성 맵
     */
    public KakaoOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    /**
     * 카카오 사용자의 고유 ID를 반환합니다. 카카오 API 응답의 최상위 "id" 필드에서 값을 가져옵니다.
     *
     * @return 카카오 사용자 고유 ID (문자열로 변환)
     */
    @Override
    public String getId() {
        return String.valueOf(attributes.get("id"));
    }

    /**
     * 카카오 사용자의 닉네임을 반환합니다. 카카오 API 응답의 "properties.nickname" 경로에서 값을 추출합니다.
     *
     * @return 카카오 사용자 닉네임 (없으면 null)
     */
    @Override
    public String getNickname() {
        Map<String, Object> properties = (Map<String, Object>) attributes.get("properties");
        return properties != null ? (String) properties.get("nickname") : null;
    }

    /**
     * 카카오 사용자의 이메일 주소를 반환합니다. 카카오 API 응답의 "kakao_account.email" 경로에서 값을 추출합니다.
     *
     * @return 카카오 사용자 이메일 주소 (없으면 null)
     */
    @Override
    public String getEmail() {
        Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
        return kakaoAccount != null ? (String) kakaoAccount.get("email") : null;
    }

    /**
     * 카카오 사용자의 프로필 이미지 URL을 반환합니다. 다음 순서로 프로필 이미지를 찾습니다: 1. properties.profile_image 2.
     * kakao_account.profile.profile_image_url 3. 위 두 경로 모두 없으면 기본 프로필 이미지 URL 반환
     *
     * @return 카카오 사용자 프로필 이미지 URL
     */
    @Override
    public String getProfileImageUrl() {
        Map<String, Object> properties = (Map<String, Object>) attributes.get("properties");
        if (properties != null && properties.get("profile_image") != null) {
            return (String) properties.get("profile_image");
        }

        Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
        if (kakaoAccount != null) {
            Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
            if (profile != null && profile.get("profile_image_url") != null) {
                return (String) profile.get("profile_image_url");
            }
        }

        return defaultProfileUrl;
    }

    @Override
    public String getName() {
        Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
        if (kakaoAccount != null && kakaoAccount.get("name") != null) {
            return (String) kakaoAccount.get("name");
        }
        return getNickname();
    }

    @Override
    public String getPhone() {
        Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
        if (kakaoAccount != null && kakaoAccount.get("phone_number") != null) {
            String phoneNumber = (String) kakaoAccount.get("phone_number");

            if (phoneNumber.startsWith("+82")) {
                return phoneNumber.replace("+82", "0").replaceAll("[- ]", "");
            }
            return phoneNumber;
        }
        return null;
    }
}
