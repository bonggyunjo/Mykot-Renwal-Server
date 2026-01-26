package com.mrpd.server.domain.user.controller;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.AppleService;
import com.mrpd.server.global.jwt.TokenService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth/apple")
public class AppleController {

    private final AppleService appleService;
    private final TokenService tokenService;

    @Value("${custom.site.frontUrl}")
    private String frontUrl;

    @PostMapping("/callback")
    public void appleLogin(@RequestParam String id_token, HttpServletResponse response)
            throws IOException {
        User user = appleService.findOrCreateAppleUser(id_token);

        String accessToken = tokenService.makeAuthCookies(user, response);

        boolean isNewUser = (user.getName() == null || user.getName().isBlank());

        String targetUrl =
                UriComponentsBuilder.fromUriString(frontUrl)
                        .path("/login-callback")
                        .queryParam("accessToken", accessToken)
                        .queryParam("provider", "APPLE")
                        .queryParam("isNewUser", isNewUser)
                        .build()
                        .toUriString();

        response.sendRedirect(targetUrl);
    }
}
