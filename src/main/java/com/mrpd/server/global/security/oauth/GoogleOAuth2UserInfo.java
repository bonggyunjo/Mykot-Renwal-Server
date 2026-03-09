package com.mrpd.server.global.security.oauth;

import java.util.Map;

public class GoogleOAuth2UserInfo extends OAuth2UserInfo {
    /**
     * 구글 OAuth2 사용자 정보 생성자
     *
     * @param attributes 구글로부터 받은 사용자 정보 속성 맵
     */
    public GoogleOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    /**
     * 구글 사용자의 고유 ID를 반환합니다. 구글 OAuth2 API 응답의 "sub" (subject) 필드에서 값을 가져옵니다.
     *
     * @return 구글 사용자 고유 ID
     */
    @Override
    public String getId() {
        return (String) attributes.get("sub"); // Google의 고유 ID
    }

    /**
     * 구글 사용자의 이름을 반환합니다. 구글 OAuth2 API 응답의 "name" 필드에서 값을 가져옵니다.
     *
     * @return 구글 사용자 이름
     */
    @Override
    public String getNickname() {
        return null;
    }

    /**
     * 구글 사용자의 이메일 주소를 반환합니다. 구글 OAuth2 API 응답의 "email" 필드에서 값을 가져옵니다.
     *
     * @return 구글 사용자 이메일 주소
     */
    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }

    /**
     * 구글 사용자의 프로필 이미지 URL을 반환합니다. 구글 OAuth2 API 응답의 "picture" 필드에서 값을 가져옵니다.
     *
     * @return 구글 사용자 프로필 이미지 URL
     */
    @Override
    public String getProfileImageUrl() {
        return (String) attributes.get("picture");
    }

    @Override
    public String getName() {
        String familyName = (String) attributes.get("family_name");
        String givenName = (String) attributes.get("given_name");

        if (familyName != null && givenName != null) {
            return familyName + givenName;
        }
        return givenName != null ? givenName : (String) attributes.get("name");
    }

    @Override
    public String getPhone() {
        return (String) attributes.get("phone_number");
    }
}
