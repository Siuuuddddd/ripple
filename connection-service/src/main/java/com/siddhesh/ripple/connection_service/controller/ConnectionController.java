package com.siddhesh.ripple.connection_service.controller;


import com.siddhesh.ripple.connection_service.auth.UserContextHolder;
import com.siddhesh.ripple.connection_service.entities.Person;
import com.siddhesh.ripple.connection_service.service.ConnectionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/core")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;

    @GetMapping("/first-degree")
    public ResponseEntity<List<Person>> getFirstConnections() {
        Long userId = UserContextHolder.getCurrentUserId();
        return ResponseEntity.ok(connectionService.getFirstDegreeConnections(userId));
    }

    @PostMapping("/request/{userId}")
    public ResponseEntity<Boolean>sendConnectionRequest(@PathVariable Long userId){
        return ResponseEntity.ok(connectionService.sendConnectionRequest(userId));
    }

    @PostMapping("/accept/{userId}")
    public ResponseEntity<Boolean>acceptConnection(@PathVariable Long userId){
        return ResponseEntity.ok(connectionService.acceptConnectionRequest(userId));
    }

    @PostMapping("/reject/{userId}")
    public ResponseEntity<Boolean> rejectConnectionRequest(@PathVariable Long userId) {
        return ResponseEntity.ok(connectionService.rejectConnectionRequest(userId));
    }

}
