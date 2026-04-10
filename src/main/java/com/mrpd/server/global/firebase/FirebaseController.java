package com.mrpd.server.global.firebase;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    @PostMapping("/push/chat")
    public ResponseEntity<RsData<String>> sendChatPushNotification(
            @RequestParam Long receiverId,
            @RequestParam String senderName,
            @RequestParam String message,
            @RequestParam String roomId
    ) {
        firebaseService.sendPushNotificationToUser(
                receiverId, 
                senderName + "님의 메시지 💬",
                message,
                roomId 
        );

        return ResponseEntity.ok(new RsData<>("200-1", "채팅 푸시 알림 발송 완료", "Success"));
    }

    @DeleteMapping("/token/{userId}")
    public ResponseEntity<RsData<String>> deleteToken(@PathVariable Long userId) {
    firebaseService.deleteFcmToken(userId);
    return ResponseEntity.ok(new RsData<>("200-1", "FCM 토큰 삭제 완료", "Success"));
}
}