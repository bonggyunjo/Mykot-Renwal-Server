package com.mrpd.server.domain.user.controller;

import com.mrpd.server.domain.user.dto.request.LoginRequest;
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

    @Value("${apple.client-id}")
    private String clientId;

    @Value("${apple.redirect-uri}")
    private String redirectUri;

    @GetMapping("/login")
    public void redirectToApple(HttpServletResponse response) throws IOException {
        String appleAuthUrl =
                UriComponentsBuilder.fromUriString("https://appleid.apple.com/auth/authorize")
                        .queryParam("client_id", clientId)
                        .queryParam("redirect_uri", redirectUri)
                        .queryParam("response_type", "code id_token")
                        .queryParam("scope", "name email")
                        .queryParam("response_mode", "form_post")
                        .build()
                        .toUriString();

        response.sendRedirect(appleAuthUrl);
    }

    @PostMapping("/callback")
    public void appleLogin(
            @RequestParam("id_token") String idToken,
            @RequestParam(value = "code", required = false) String code,
            HttpServletResponse response)
            throws IOException {
        try {
            User user = appleService.findOrCreateAppleUser(idToken);

            String accessToken = tokenService.makeAuthCookies(user, response, true);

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
        } catch (com.mrpd.server.global.exeption.BusinessLogicException e) {
            String errorUrl =
                    UriComponentsBuilder.fromUriString(frontUrl)
                            .path("/login-callback")
                            .queryParam("error", "EMAIL_ALREADY_EXISTS")
                            .build()
                            .toUriString();

            response.setStatus(HttpServletResponse.SC_FOUND);
            response.setHeader("Location", errorUrl);
            response.sendRedirect(errorUrl);
        } catch (Exception e) {
            response.sendRedirect(frontUrl + "/login");
        }
    }
}
