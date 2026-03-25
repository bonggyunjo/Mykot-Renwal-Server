package com.mrpd.server.global.firebase;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/firebase")
@RequiredArgsConstructor
public class FirebaseController {

    private final FirebaseService firebaseService;

    @GetMapping("/token")
    public ResponseEntity<RsData<Map<String, String>>> getFirebaseToken(
            @CurrentUser User user
    ) {
        String customToken = firebaseService.createCustomToken(user.getId());

        Map<String, String> data = new HashMap<>();
        data.put("firebaseToken", customToken);

        RsData<Map<String, String>> rsData = new RsData<>("200-1", "Firebase 토큰 발급 성공", data);

        return ResponseEntity.ok(rsData);
    }
}