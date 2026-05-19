package com.mrpd.server.domain.notification.service;

import com.mrpd.server.domain.user.entity.User; // User 엔티티 import

public interface NotificationService {
    /**
     * 알림을 발송합니다.
     * @param receiver 알림을 받을 사용자
     * @param domain 알림이 발생한 도메인 (예: "COMMUNITY", "ROUTE")
     * @param targetTitle 알림의 제목 또는 내용 요약
     * @param message 알림 상세 메시지 (삭제 사유 등)
     */
    void sendNotification(User receiver, String domain, String targetTitle, String message);
}