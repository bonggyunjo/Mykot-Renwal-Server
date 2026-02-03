package com.mrpd.server.global.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {
    @Value("${custom.site.frontUrl}")
    private String frontUrl;

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        String targetUrl =
                UriComponentsBuilder.fromUriString(frontUrl)
                        .path("/login-callback")
                        .build()
                        .toUriString();

        String errorMessage = exception.getMessage();

        if (errorMessage != null) {
            System.out.println("🚩 OAuth2 실패 메시지: " + errorMessage);

            if (errorMessage.contains("이미 가입된 이메일입니다.")) {
                targetUrl =
                        UriComponentsBuilder.fromUriString(targetUrl)
                                .queryParam("error", "EMAIL_ALREADY_EXISTS")
                                .build()
                                .toUriString();
            }
        }

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
