package com.mrpd.server.domain.notification.service;

import com.mrpd.server.domain.notification.entity.Notification;
import com.mrpd.server.domain.notification.repository.NotificationRepository;
import com.mrpd.server.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public void sendNotification(User receiver, String domain, String targetTitle, String message) {
        Notification notification = Notification.builder()
                .receiver(receiver)
                .targetDomain(domain)
                .targetTitle(targetTitle)
                .message(message)
                .isRead(false)
                .build();

        notificationRepository.save(notification);
    }
}