package com.mrpd.server.domain.notification.service;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.notification.DomainType;

public interface NotificationService {
    // 관리자가 삭제 시 사용자에게 알렘 발송하는 선언부
    void sendNotification(User receiver, DomainType domain, String targetTitle, String message);

    // 관리자 전체에게 알림을 발송하는 메서드
    void sendNotificationToAdmins(DomainType domain, String targetTitle, String message);

    // 여행친구/고수에게 문의 알림톡 발송
    void sendInquiryAlimtalk(Long senderId, Long receiverId, String message);
}
