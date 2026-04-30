package com.siddhesh.ripple.notification_service.consumer;

import com.siddhesh.ripple.connection_service.event.AcceptConnectionRequestEvent;
import com.siddhesh.ripple.connection_service.event.SendConnectionRequestEvent;
import com.siddhesh.ripple.notification_service.service.SendNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConnectionsServiceConsumer {

    private final SendNotification sendNotification;

    @KafkaListener(topics = "send-connection-request-topic")
    public void handleSendConnectionRequest(SendConnectionRequestEvent sendConnectionRequestEvent) {
          String message = "You have a recieved a connection request "+sendConnectionRequestEvent.getSenderId();
          sendNotification.sendNotification(sendConnectionRequestEvent.getSenderId(),message);
    }


    @KafkaListener(topics = "accept-connection-request-topic")
    public void handleAcceptConnectionRequest(AcceptConnectionRequestEvent acceptConnectionRequestEvent) {
          String message = "Your request has been accepted by  "+acceptConnectionRequestEvent.getSenderId();
          sendNotification.sendNotification(acceptConnectionRequestEvent.getSenderId(),message);
    }

}
