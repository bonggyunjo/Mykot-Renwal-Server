package com.mrpd.server.domain.user.service;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.security.oauth.AppleTokenParser;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppleService {
    private final AppleTokenParser appleTokenParser;
    private final UserService userService;

    @Transactional
    public User findOrCreateAppleUser(String idToken, String nameFromClient) {
        Map<String, String> appleInfo = appleTokenParser.parseAppleIdToken(idToken);
        String email = appleInfo.get("email");
        String sub = appleInfo.get("sub");

        String nickname =
                (nameFromClient != null && !nameFromClient.isBlank())
                        ? nameFromClient
                        : "apple_" + sub;
        return userService.findOrCreateSocialUser(
                email, "apple", sub, nickname, nameFromClient, "");
    }
}
