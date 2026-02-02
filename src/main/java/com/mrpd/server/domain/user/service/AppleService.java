package com.mrpd.server.domain.user.service;

import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.security.oauth.AppleTokenParser;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppleService {
    private final AppleTokenParser appleTokenParser;
    private final UserRepository userRepository;

    @Transactional
    public User findOrCreateAppleUser(String idToken) {
        Map<String, String> appleInfo = appleTokenParser.parseAppleIdToken(idToken);

        String email = appleInfo.get("email");
        String sub = appleInfo.get("sub");

        return userRepository
                .findByEmail(email)
                .map(
                        user -> {
                            if (user.getSsoProvider() == null) {
                                user.setSsoProvider("apple");
                            }
                            return userRepository.save(user);
                        })
                .orElseGet(
                        () -> {
                            User newUser =
                                    User.builder()
                                            .accountId("apple_" + sub)
                                            .email(email)
                                            .nickname("AppleUser_" + sub.substring(0, 5))
                                            .ssoProvider("apple")
                                            .role(Role.USER)
                                            .build();
                            return userRepository.save(newUser);
                        });
    }
}
