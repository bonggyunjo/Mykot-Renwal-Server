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

        if (senderName == null || senderName.trim().isEmpty() || "null".equals(senderName)) {
            System.out.println(" 발신자 이름이 비어있어 유령 푸시 발송을 차단합니다.");
            return;
        }

        String targetToken = getFcmTokenFromFirestore(userId);
        if (targetToken == null || targetToken.isEmpty()) return;

        int unreadCount = getUnreadCountFromFirestore(roomId);

        String notificationTitle = senderName + (unreadCount > 1 ? " (" + unreadCount + ")" : "");
        String notificationBody = messageText;

        try {
            Notification notification =
                    Notification.builder()
                            .setTitle(notificationTitle)
                            .setBody(notificationBody)
                            .build();

            Message message =
                    Message.builder()
                            .setToken(targetToken)
                            .setNotification(notification)
                            .setAndroidConfig(
                                    AndroidConfig.builder()
                                            .setPriority(AndroidConfig.Priority.HIGH)
                                            .setCollapseKey("chat_messages")
                                            .setNotification(
                                                    AndroidNotification.builder()
                                                            .setChannelId("chat-messages")
                                                            .setIcon("ic_notification")
                                                            .setTag("chat_" + roomId)
                                                            .build())
                                            .build())
                            .setApnsConfig(
                                    com.google.firebase.messaging.ApnsConfig.builder()
                                            .putHeader("apns-priority", "10")
                                            .putHeader("apns-push-type", "alert")
                                            .setAps(
                                                    com.google.firebase.messaging.Aps.builder()
                                                            .setCategory("chat_messages")
                                                            .setThreadId("chat_" + roomId)
                                                            .setSound("default")
                                                            .build())
                                            .build())
                            .putData("roomId", roomId)
                            .putData("senderName", senderName)
                            .build();

            FirebaseMessaging.getInstance().send(message);
        } catch (Exception e) {
            System.err.println("알림 발송 에러: " + e.getMessage());
        }
    }

    public void sendPostCommentPushNotification(
            Long receiverUserId, String commenterName, String postTitle, Long postId) {

        String targetToken = getFcmTokenFromFirestore(receiverUserId);
        if (targetToken == null || targetToken.isEmpty()) return;

        String notificationTitle = "새로운 댓글이 등록되었습니다.";
        String notificationBody = commenterName + "님이 [" + postTitle + "] 게시글에 댓글을 남겼습니다.";

        try {
            Notification notification =
                    Notification.builder()
                            .setTitle(notificationTitle)
                            .setBody(notificationBody)
                            .build();

            Message message =
                    Message.builder()
                            .setToken(targetToken)
                            .setNotification(notification)
                            .setAndroidConfig(
                                    AndroidConfig.builder()
                                            .setPriority(AndroidConfig.Priority.HIGH)
                                            .setNotification(
                                                    AndroidNotification.builder()
                                                            .setChannelId("chat-messages")
                                                            .setIcon("ic_notification")
                                                            .build())
                                            .build())
                            .putData("url", "mykot://post/" + postId)
                            .build();

            String response = FirebaseMessaging.getInstance().send(message);
            System.out.println("댓글 푸시 알림 발송 성공! FCM Message ID: " + response);
        } catch (Exception e) {
            System.err.println("댓글 푸시 알림 발송 에러: " + e.getMessage());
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
