package com.siddhesh.ripple.connection_service.event;

import lombok.Builder;
import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Builder
public class AcceptConnectionRequestEvent {

    private Long senderId;
    private Long receiverId;
}
