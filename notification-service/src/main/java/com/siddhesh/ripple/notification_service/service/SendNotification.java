package com.siddhesh.ripple.notification_service.service;

import com.siddhesh.ripple.notification_service.entity.Notification;
import com.siddhesh.ripple.notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SendNotification {

    private final NotificationRepository notificationRepository;

    public void sendNotification(Long userId,String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setMessage(message);

        notificationRepository.save(notification);
    }
}
