package com.mrpd.server.domain.user.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mrpd.server.domain.loginhistory.service.LoginHistoryService;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.service.AppleService;
import com.mrpd.server.global.jwt.TokenService;
import com.mrpd.server.global.util.Ut;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth/apple")
public class AppleController {

    private final AppleService appleService;
    private final TokenService tokenService;
    private final LoginHistoryService loginHistoryService;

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
            @RequestParam(value = "user", required = false) String userJson,
            HttpServletResponse response,
            HttpServletRequest request)
            throws IOException {

        String baseUrl =
                request.getHeader("user-agent").toLowerCase().contains("mykotapp")
                        ? "mykot:/"
                        : frontUrl;
        try {
            String fullName = null;
            if (userJson != null) {
                fullName = extractAppleName(userJson);
            }

            User user = appleService.findOrCreateAppleUser(idToken, fullName);

            String clientIp = Ut.http.getClientIp(request);
            String userAgent = request.getHeader("User-Agent");
            
            loginHistoryService.recordSuccess(user, clientIp, userAgent);

            String accessToken = tokenService.makeAuthCookies(user, response, true);

            boolean isNewUser = false;

            if (user.getRoles() != null && user.getRoles().contains(Role.GUEST)) {
                isNewUser = true;
            }

            String targetUrl =
                    UriComponentsBuilder.fromUriString(baseUrl + "/login-callback")
                            .queryParam("accessToken", accessToken)
                            .queryParam("provider", "APPLE")
                            .queryParam("isNewUser", isNewUser)
                            .queryParam("name", user.getName())
                            .encode()
                            .build()
                            .toUriString();

            response.sendRedirect(targetUrl);
        } catch (com.mrpd.server.global.exeption.BusinessLogicException e) {
            String errorUrl =
                    UriComponentsBuilder.fromUriString(baseUrl + "/login-callback")
                            .queryParam("error", "EMAIL_ALREADY_EXISTS")
                            .build()
                            .toUriString();

            response.setStatus(HttpServletResponse.SC_FOUND);
            response.setHeader("Location", errorUrl);
            response.sendRedirect(errorUrl);
        } catch (Exception e) {
            response.sendRedirect(baseUrl + "/login");
        }
    }

    private String extractAppleName(String userJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(userJson);
            JsonNode nameNode = root.path("name");

            String lastName = nameNode.path("lastName").asText("").trim();
            String firstName = nameNode.path("firstName").asText("").trim();

            String fullName = lastName + firstName;
            return fullName.isBlank() ? null : fullName;
        } catch (Exception e) {
            return null;
        }
    }
}
