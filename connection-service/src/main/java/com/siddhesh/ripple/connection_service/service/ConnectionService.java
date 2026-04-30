package com.siddhesh.ripple.connection_service.service;

import com.siddhesh.ripple.connection_service.auth.UserContextHolder;
import com.siddhesh.ripple.connection_service.entities.Person;
import com.siddhesh.ripple.connection_service.event.AcceptConnectionRequestEvent;
import com.siddhesh.ripple.connection_service.event.SendConnectionRequestEvent;
import com.siddhesh.ripple.connection_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConnectionService {

    private final PersonRepository personRepository;
    private final KafkaTemplate<Long, SendConnectionRequestEvent> sendRequestKafkaTemplate;
    private final KafkaTemplate<Long, AcceptConnectionRequestEvent> acceptRequestKafkaTemplate;

    public List<Person> getFirstDegreeConnections(Long userId) {
        return personRepository.getFirstDegreeOfConnections(userId);
    }

    public Boolean sendConnectionRequest(Long receiverId) {
        Long senderId = UserContextHolder.getCurrentUserId();
        if (senderId.equals(receiverId)) {
            throw new RuntimeException("Both sender and receiver id are equal");
        }

        boolean alreadySentRequest = personRepository.connectionRequestExists(senderId, receiverId);
        if (alreadySentRequest) {
            throw new RuntimeException("Connection request already exists");
        }
        boolean alreadyConnected = personRepository.alreadyConnected(senderId, receiverId);
        if (alreadyConnected) {
            throw new RuntimeException("Already connected,cannot add connection request");
        }
        personRepository.addConnectionRequest(senderId, receiverId);
        SendConnectionRequestEvent sendConnectionRequestEvent = SendConnectionRequestEvent.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .build();

        sendRequestKafkaTemplate.send("send-connection-request-topic", sendConnectionRequestEvent);
        return true;

    }

    public Boolean acceptConnectionRequest(Long senderId) {
        Long recieverId = UserContextHolder.getCurrentUserId();
        boolean connectionRequestExists = personRepository.connectionRequestExists(senderId, recieverId);
        if (!connectionRequestExists) {
            throw new RuntimeException("Connection request already exists");
        }
        personRepository.acceptConnectionRequest(recieverId, recieverId);
        AcceptConnectionRequestEvent acceptConnectionRequestEvent = AcceptConnectionRequestEvent.builder()
                .senderId(senderId)
                .receiverId(recieverId)
                .build();
        acceptRequestKafkaTemplate.send("accept-connection-request-topic", acceptConnectionRequestEvent);
        return true;
    }

    public Boolean rejectConnectionRequest(Long senderId) {
        Long currentUserId = UserContextHolder.getCurrentUserId();
        boolean connectionRequestExists = personRepository.connectionRequestExists(currentUserId, senderId);
        if (!connectionRequestExists) {
            throw new RuntimeException("Connection request already exists");
        }
        personRepository.rejectConnectionRequest(currentUserId, senderId);
        return true;
    }
}
