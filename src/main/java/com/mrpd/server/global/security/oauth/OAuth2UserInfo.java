package com.mrpd.server.global.security.oauth;

import java.util.Map;

public abstract class OAuth2UserInfo {

    protected Map<String, Object> attributes;

    /**
     * OAuth2UserInfo 생성자
     *
     * @param attributes OAuth2 제공자로부터 받은 사용자 정보 속성 맵
     */
    public OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    /**
     * OAuth2 제공자에서 발급한 사용자의 고유 ID를 반환합니다.
     *
     * @return 사용자 고유 ID
     */
    public abstract String getId();

    /**
     * 사용자의 닉네임을 반환합니다.
     *
     * @return 사용자 닉네임
     */
    public abstract String getNickname();

    /**
     * 사용자의 이메일 주소를 반환합니다.
     *
     * @return 사용자 이메일 주소
     */
    public abstract String getEmail();

    /**
     * 사용자의 프로필 이미지 URL을 반환합니다.
     *
     * @return 프로필 이미지 URL
     */
    public abstract String getProfileImageUrl();

    public abstract String getName();

    public abstract String getPhone();
}
