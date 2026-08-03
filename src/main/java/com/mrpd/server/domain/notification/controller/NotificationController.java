package com.mrpd.server.domain.notification.controller;

import com.mrpd.server.domain.notification.entity.Notification;
import com.mrpd.server.domain.notification.repository.NotificationRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;

    @GetMapping
    public RsData<List<NotificationDto>> getMyNotifications(@CurrentUser SecurityUser user) {
        User receiver = User.builder().id(user.getId()).build();
        List<Notification> notifications =
                notificationRepository.findAllByReceiverOrderByCreatedAtDesc(receiver);

        List<NotificationDto> dtos =
                notifications.stream().map(NotificationDto::new).collect(Collectors.toList());

        return new RsData<>("200", "알림 목록을 성공적으로 불러왔습니다.", dtos);
    }

    @GetMapping("/unread-count")
    public RsData<Long> getUnreadCount(@CurrentUser SecurityUser user) {
        User receiver = User.builder().id(user.getId()).build();
        long count = notificationRepository.countByReceiverAndIsReadFalse(receiver);
        return new RsData<>("200", "성공", count);
    }

    @PatchMapping("/{notificationId}/read")
    public RsData<Void> readNotification(@PathVariable Long notificationId) {
        Notification notification =
                notificationRepository
                        .findById(notificationId)
                        .orElseThrow(() -> new IllegalArgumentException("알림을 찾을 수 없습니다."));

        notification.read();
        notificationRepository.save(notification);

        return new RsData<>("200", "읽음 처리되었습니다.", null);
    }

    @PostMapping("/inquiry")
    public RsData<Void> sendInquiryNotification(
            @CurrentUser SecurityUser user, @RequestBody InquiryNotificationRequest request) {

        // 프론트엔드에서 더 이상 호출하지 않지만 하위 호환성을 위해 유지.
        notificationService.sendInquiryAlimtalk(
                user.getId(), request.getTargetUserId(), "새로운 문의가 접수되었습니다.");
        return new RsData<>("200", "문의 알림이 요청되었습니다.", null);
    }

    @lombok.Data
    public static class InquiryNotificationRequest {
        private Long targetUserId;
    }

    private final com.mrpd.server.domain.notification.service.NotificationService
            notificationService;

    @lombok.Getter
    public static class NotificationDto {
        private Long id;
        private String targetTitle;
        private String message;
        private boolean isRead;

        public NotificationDto(Notification n) {
            this.id = n.getId();
            this.targetTitle = n.getTargetTitle();
            this.message = n.getMessage();
            this.isRead = n.isRead();
        }
    }
}
