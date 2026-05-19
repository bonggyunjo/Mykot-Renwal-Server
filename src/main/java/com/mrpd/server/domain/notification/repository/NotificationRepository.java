package com.mrpd.server.domain.notification.repository;

import com.mrpd.server.domain.notification.entity.Notification;
import com.mrpd.server.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByReceiverOrderByCreatedAtDesc(User receiver);
    
    long countByReceiverAndIsReadFalse(User receiver);
}