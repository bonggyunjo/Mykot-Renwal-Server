package com.mrpd.server.global.firebase;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.cloud.FirestoreClient;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.AndroidNotification;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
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

    public String getFcmTokenFromFirestore(Long userId) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentSnapshot document =
                    db.collection("users").document(String.valueOf(userId)).get().get();

            if (document.exists() && document.contains("fcmToken")) {
                return document.getString("fcmToken");
            }
            return null;
        } catch (Exception e) {
            System.err.println("FCM 토큰 조회 실패: " + e.getMessage());
            return null;
        }
    }

    private int getUnreadCountFromFirestore(String roomId) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentSnapshot roomDoc = db.collection("rooms").document(roomId).get().get();
            if (roomDoc.exists() && roomDoc.contains("unreadCount")) {
                return roomDoc.getLong("unreadCount").intValue();
            }
        } catch (Exception e) {
            System.err.println("unreadCount 조회 실패: " + e.getMessage());
        }
        return 0;
    }

    public void sendPushNotificationToUser(
            Long userId, String senderName, String messageText, String roomId) {
        String targetToken = getFcmTokenFromFirestore(userId);
        if (targetToken == null || targetToken.isEmpty()) return;

        String safeSenderName =
                (senderName == null || senderName.trim().isEmpty()) ? "알 수 없는 사용자" : senderName;

        int unreadCount = getUnreadCountFromFirestore(roomId);

<<<<<<< HEAD
        // 1. 발신자 이름을 제목(Title)으로, 메시지를 내용(Body)으로 설정 (카카오톡 스타일)
        // 이름이 없을 경우를 대비해 safeSenderName 처리
        String safeSenderName =
                (senderName == null || senderName.trim().isEmpty()) ? "MYKOT" : senderName;
        String notificationTitle =
                safeSenderName + (unreadCount > 1 ? " (" + unreadCount + ")" : "");
=======
        String notificationTitle =
                safeSenderName + (unreadCount > 0 ? " (" + unreadCount + ")" : "");
>>>>>>> d1eaab2fe7ad68bc847abe02af13a1e5a082609b
        String notificationBody = messageText;

        try {
            // 2. 알림 객체 생성 (중복 방지를 위해 하나만 생성해서 공유)
            Notification notification =
                    Notification.builder()
                            .setTitle(notificationTitle)
                            .setBody(notificationBody)
                            .build();

            Message message =
                    Message.builder()
                            .setToken(targetToken)
                            .setNotification(notification) // 공통 알림 설정
                            .setAndroidConfig(
                                    AndroidConfig.builder()
                                            .setPriority(AndroidConfig.Priority.HIGH)
                                            .setCollapseKey("chat_messages")
                                            .setNotification(
                                                    AndroidNotification.builder()
                                                            .setChannelId("chat-messages")
                                                            .setIcon("ic_notification")
                                                            .setTag("chat_" + roomId)
                                                            // .setClickAction 제거됨 (JS에서 처리)
                                                            .build())
                                            .build())
                            .setApnsConfig(
                                    com.google.firebase.messaging.ApnsConfig.builder()
                                            .setAps(
                                                    com.google.firebase.messaging.Aps.builder()
                                                            .setCategory("chat_messages")
                                                            .setThreadId("chat_" + roomId)
                                                            .build())
                                            .build())
                            .putData("roomId", roomId)
<<<<<<< HEAD
                            .putData("senderName", safeSenderName) // 프론트 이동 처리를 위해 이름 전달
=======
>>>>>>> d1eaab2fe7ad68bc847abe02af13a1e5a082609b
                            .build();

            FirebaseMessaging.getInstance().send(message);
        } catch (Exception e) {
            System.err.println("알림 발송 에러: " + e.getMessage());
        }
    }

    public void deleteFcmToken(Long userId) {
        Firestore db = FirestoreClient.getFirestore();

        try {
            db.collection("users").document(String.valueOf(userId)).update("fcmToken", null).get();

            System.out.println("유저 " + userId + "의 FCM 토큰 삭제 완료");
        } catch (Exception e) {
            System.err.println("FCM 토큰 삭제 에러: " + e.getMessage());
        }
    }
}
