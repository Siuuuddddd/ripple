package com.siddhesh.ripple.notification_service.clients;


import com.siddhesh.ripple.notification_service.dto.PersonDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "connections-service", path = "/connections")
public interface ConnectionClients {

    @GetMapping("/core/first-degree")
    List<PersonDto> getFirstConnections(Long userId);

}
