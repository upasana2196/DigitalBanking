package com.digitalbanking.controller;

import com.digitalbanking.dto.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/notifications")
public class MockNotificationController {

    @PostMapping("/send")
    public ResponseEntity<Void> sendNotification(
            @RequestBody NotificationRequest request) {

        // Log only – do not send real SMS/email
        log.info("MOCK Notification sent: {}", request);

        return ResponseEntity.accepted().build();
    }
}


