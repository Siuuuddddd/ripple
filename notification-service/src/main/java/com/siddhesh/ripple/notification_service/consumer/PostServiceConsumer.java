package com.siddhesh.ripple.notification_service.consumer;

import com.siddhesh.ripple.notification_service.clients.ConnectionClients;
import com.siddhesh.ripple.notification_service.dto.PersonDto;
import com.siddhesh.ripple.notification_service.entity.Notification;
import com.siddhesh.ripple.notification_service.repository.NotificationRepository;
import com.siddhesh.ripple.post_service.event.PostCreatedEvent;
import com.siddhesh.ripple.post_service.event.PostLikedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostServiceConsumer {
    private final NotificationRepository notificationRepository;

    private final ConnectionClients connectionClients;

    @KafkaListener(topics = "post-created-topic")
    public void handlePostCreated(PostCreatedEvent postCreatedEvent) {
        List<PersonDto> connections = connectionClients.getFirstConnections(postCreatedEvent.getCreatorId());
        for (PersonDto connection : connections) {
           sendNotification(connection.getUserId(),"Your connection:"+postCreatedEvent.getCreatorId()+" has been created");
        }
    }

    @KafkaListener(topics = "post-liked-topic")
    public void handlePostLiked(PostLikedEvent postLikedEvent) {
        String format = "Your post has been liked by "+postLikedEvent.getLikedByUserId();
        sendNotification(postLikedEvent.getCreatorId(),format);

    }



    public void sendNotification(Long userId,String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setMessage(message);

        notificationRepository.save(notification);
    }

}
