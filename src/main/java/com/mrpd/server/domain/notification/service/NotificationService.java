package com.mrpd.server.domain.notification.service;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.notification.DomainType;

public interface NotificationService {
    void sendNotification(User receiver, DomainType domain, String targetTitle, String message);
}
