package com.mrpd.server.global.security;

import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.security.oauth.OAuth2UserInfo;
import com.mrpd.server.global.security.oauth.OAuth2UserInfoFactory;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Slf4j
@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    /**
     * OAuth2 인증 후 사용자 정보를 로드하고 처리합니다. Spring Security의 기본 loadUser를 실행한 후, 제공자별로 사용자 정보를 파싱하고 DB에서
     * 사용자를 찾거나 생성한 뒤 SecurityUser 객체로 반환합니다.
     *
     * @param userRequest OAuth2 사용자 요청 객체 (공급자 정보 및 액세스 토큰 포함)
     * @return SecurityUser 객체 (인증된 사용자 정보)
     * @throws OAuth2AuthenticationException OAuth2 인증 처리 중 오류 발생 시
     */
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        OAuth2UserInfo userInfo =
                OAuth2UserInfoFactory.getOAuth2UserInfo(registrationId, oAuth2User.getAttributes());

        User user = findOrCreateUser(userInfo, registrationId);

        return new SecurityUser(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                "",
                user.getAuthorities(), // attributes
                oAuth2User.getAttributes(),
                registrationId.toUpperCase());
    }

    /**
     * OAuth2 사용자 정보를 기반으로 DB에서 사용자를 찾거나 새로 생성합니다.
     *
     * <p>- 기존 사용자: 이메일로 조회하여 존재하면 해당 사용자 반환 (SSO 제공자 정보 업데이트 가능) - 신규 사용자: 이메일이 없으면 새 사용자 생성 후 저장
     *
     * @param userInfo OAuth2 제공자로부터 파싱된 사용자 정보
     * @param registrationId OAuth2 클라이언트 등록 ID (예: "kakao", "google")
     * @return 찾거나 생성된 User 엔티티
     */
    private User findOrCreateUser(OAuth2UserInfo userInfo, String registrationId) {
        String email = userInfo.getEmail();

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();

            if (user.getSsoProvider() == null) {
                user.setSsoProvider(registrationId);
                userRepository.save(user);
            }
        } else {
            user =
                    User.builder()
                            .accountId(registrationId + "_" + userInfo.getId())
                            .email(email)
                            .nickname(userInfo.getNickname())
                            .ssoProvider(registrationId)
                            .role(Role.USER)
                            .build();
            userRepository.save(user);
        }

        return user;
    }
}
