package com.mrpd.server.global.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import org.springframework.stereotype.Service;

@Service
public class FirebaseService {

    public String createCustomToken(Long userId) {
        try {
            String uid = String.valueOf(userId);
            
            return FirebaseAuth.getInstance().createCustomToken(uid);
        } catch (FirebaseAuthException e) {
            throw new RuntimeException("Firebase 커스텀 토큰 발급 중 오류가 발생했습니다.", e);
        }
    }
}