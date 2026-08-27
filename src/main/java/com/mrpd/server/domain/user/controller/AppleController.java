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
    public void redirectToApple(
            @RequestParam(value = "isApp", defaultValue = "false") boolean isApp,
            HttpServletResponse response)
            throws IOException {

        String stateValue = isApp ? "app" : "web";

        String appleAuthUrl =
                UriComponentsBuilder.fromUriString("https://appleid.apple.com/auth/authorize")
                        .queryParam("client_id", clientId)
                        .queryParam("redirect_uri", redirectUri)
                        .queryParam("response_type", "code id_token")
                        .queryParam("scope", "name email")
                        .queryParam("response_mode", "form_post")
                        .queryParam("state", stateValue) // state 파라미터 추가
                        .build()
                        .toUriString();

        response.sendRedirect(appleAuthUrl);
    }

    @PostMapping("/callback")
    public void appleLogin(
            @RequestParam("id_token") String idToken,
            @RequestParam(value = "code", required = false) String code,
            @RequestParam(value = "user", required = false) String userJson,
            @RequestParam(value = "state", required = false) String state,
            HttpServletResponse response,
            HttpServletRequest request)
            throws IOException {

        boolean isApp = "app".equalsIgnoreCase(state);

        String targetBaseUrl = isApp ? "mykot://login-callback" : frontUrl + "/login-callback";
        log.info(
                "Apple Callback - state: {}, isApp: {}, targetBaseUrl: {}",
                state,
                isApp,
                targetBaseUrl);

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
                    UriComponentsBuilder.fromUriString(targetBaseUrl)
                            .queryParam("accessToken", accessToken)
                            .queryParam("provider", "APPLE")
                            .queryParam("isNewUser", isNewUser)
                            .queryParam("name", user.getName())
                            .encode()
                            .build()
                            .toUriString();

            log.info("Apple Redirect Target: {}", targetUrl);

            if (isApp) {
                sendAppDeepLinkResponse(response, targetUrl);
            } else {
                response.sendRedirect(targetUrl);
            }

        } catch (com.mrpd.server.global.exeption.BusinessLogicException e) {
            String errorUrl =
                    UriComponentsBuilder.fromUriString(targetBaseUrl)
                            .queryParam("error", "EMAIL_ALREADY_EXISTS")
                            .build()
                            .toUriString();
            if (isApp) {
                sendAppDeepLinkResponse(response, errorUrl);
            } else {
                response.sendRedirect(errorUrl);
            }
        } catch (Exception e) {
            log.error("Apple login error", e);
            String failUrl = isApp ? "mykot://login" : (frontUrl + "/login");
            if (isApp) {
                sendAppDeepLinkResponse(response, failUrl);
            } else {
                response.sendRedirect(failUrl);
            }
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

    private void sendAppDeepLinkResponse(HttpServletResponse response, String deepLinkUrl)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        String html =
                "<!DOCTYPE html>"
                        + "<html>"
                        + "<head><meta charset=\"UTF-8\"><title>Redirecting...</title></head>"
                        + "<body>"
                        + "<script>"
                        + "  window.location.href = '"
                        + deepLinkUrl
                        + "';"
                        + "</script>"
                        + "</body>"
                        + "</html>";
        response.getWriter().write(html);
        response.getWriter().flush();
    }
}
