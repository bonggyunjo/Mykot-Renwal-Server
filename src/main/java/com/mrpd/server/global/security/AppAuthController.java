package com.mrpd.server.global.security;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AppAuthController {

    @GetMapping("/api/v1/auth/social-init")
    public void socialLoginInit(
            @RequestParam String provider,
            @RequestParam(defaultValue = "false") boolean isApp,
            HttpServletResponse response)
            throws IOException {

        ResponseCookie cookie =
                ResponseCookie.from("isApp", String.valueOf(isApp))
                        .path("/")
                        .maxAge(300)
                        .secure(true)
                        .sameSite("None")
                        .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        response.sendRedirect("/oauth2/authorization/" + provider);
    }
}
