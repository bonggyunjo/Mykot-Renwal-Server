package com.mrpd.server.global.firebase;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "FirebaseController", description = "Firebase 인증 및 FCM 푸시 알림 관리 API")
@RestController
@RequestMapping("/api/v1/firebase")
@RequiredArgsConstructor
public class FirebaseController {

    private final FirebaseService firebaseService;
    private final com.mrpd.server.domain.notification.service.NotificationService
            notificationService;

    @Operation(
            summary = "Firebase 커스텀 토큰 발급",
            description = "로그인한 사용자의 UID를 기반으로 Firebase Firestore 접근용 커스텀 토큰을 발급합니다.")
    @GetMapping("/token")
    public ResponseEntity<RsData<Map<String, String>>> getFirebaseToken(
            @Parameter(hidden = true) @CurrentUser com.mrpd.server.global.security.SecurityUser user) {
        String customToken = firebaseService.createCustomToken(user.getId());
        Map<String, String> data = new HashMap<>();
        data.put("firebaseToken", customToken);
        RsData<Map<String, String>> rsData = new RsData<>("200-1", "Firebase 토큰 발급 성공", data);
        return ResponseEntity.ok(rsData);
    }

    @Operation(summary = "채팅 푸시 알림 전송", description = "특정 사용자에게 채팅 메시지 도착 알림을 FCM을 통해 전송합니다.")
    @PostMapping("/push/chat")
    public ResponseEntity<RsData<String>> sendChatPushNotification(
            @Parameter(hidden = true) @CurrentUser com.mrpd.server.global.security.SecurityUser user,
            @Parameter(description = "수신자 ID(Long)") @RequestParam Long receiverId,
            @Parameter(description = "발신자 이름") @RequestParam String senderName,
            @Parameter(description = "메시지 내용") @RequestParam String message,
            @Parameter(description = "채팅방 ID (알림 클릭 시 이동용)") @RequestParam String roomId) {
        firebaseService.sendPushNotificationToUser(receiverId, senderName + "", message, roomId);

        // 발신자 정보를 통해 채팅 알림톡 발송 (Redis Rate Limit으로 하루 1회만 발송됨)
        if (user != null) {
            notificationService.sendInquiryAlimtalk(user.getId(), receiverId, message);
        }

        return ResponseEntity.ok(new RsData<>("200-1", "채팅 푸시 알림 발송 완료", "Success"));
    }

    @Operation(
            summary = "FCM 토큰 삭제",
            description = "로그아웃 시 해당 사용자의 FCM 토큰을 서버에서 삭제하여 알림 수신을 중단합니다.")
    @DeleteMapping("/token/{userId}")
    public ResponseEntity<RsData<String>> deleteToken(
            @Parameter(description = "삭제할 사용자의 고유 ID") @PathVariable Long userId) {
        firebaseService.deleteFcmToken(userId);
        return ResponseEntity.ok(new RsData<>("200-1", "FCM 토큰 삭제 완료", "Success"));
    }
}
