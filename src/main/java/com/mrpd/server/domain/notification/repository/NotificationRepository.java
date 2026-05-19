package com.mrpd.server.domain.notification.repository;

import com.mrpd.server.domain.notification.entity.Notification;
import com.mrpd.server.domain.user.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByReceiverOrderByCreatedAtDesc(User receiver);

    long countByReceiverAndIsReadFalse(User receiver);
}
