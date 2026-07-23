package com.mrpd.server.domain.notification.service;

import com.mrpd.server.domain.notification.entity.Notification;
import com.mrpd.server.domain.notification.repository.NotificationRepository;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.notification.DomainType;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public void sendNotification(
            User receiver, DomainType domain, String targetTitle, String message) {
        Notification notification =
                Notification.builder()
                        .receiver(receiver)
                        .targetDomain(domain.name())
                        .targetTitle(targetTitle)
                        .message(message)
                        .isRead(false)
                        .build();

        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void sendNotificationToAdmins(DomainType domain, String targetTitle, String message) {
        List<User> admins = userRepository.findByRoles(Role.ADMIN);

        for (User admin : admins) {
            sendNotification(admin, domain, targetTitle, message);
        }
    }

    private final AlimtalkService alimtalkService;
    private final org.springframework.data.redis.core.StringRedisTemplate redisTemplate;

    @Override
    @Transactional(readOnly = true)
    public void sendInquiryAlimtalk(Long senderId, Long receiverId, String message) {
        String redisKey = "alimtalk:inquiry:" + senderId + ":" + receiverId;

        // 하루에 한 번만 발송하도록 제어 (Redis)
        Boolean hasSentToday = redisTemplate.hasKey(redisKey);
        if (Boolean.TRUE.equals(hasSentToday)) {
            return; // 이미 오늘 발송됨
        }

        User sender =
                userRepository
                        .findById(senderId)
                        .orElseThrow(() -> new IllegalArgumentException("발신자를 찾을 수 없습니다."));
        User receiver =
                userRepository
                        .findById(receiverId)
                        .orElseThrow(() -> new IllegalArgumentException("수신자를 찾을 수 없습니다."));

        String senderName = sender.getNickname() != null ? sender.getNickname() : sender.getName();
        if (senderName == null) senderName = "고객";

        boolean sent =
                alimtalkService.sendInquiryAlimtalk(receiver.getPhone(), senderName, message);
        if (sent) {
            // 발송 성공 시 24시간(또는 자정까지) TTL 설정
            redisTemplate.opsForValue().set(redisKey, "1", java.time.Duration.ofHours(24));
        }
    }
}
