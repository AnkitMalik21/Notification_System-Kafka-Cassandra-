package com.producer.controller;

import com.producer.dto.NotificationRequest;
import com.producer.dto.NotificationResponse;
import com.producer.model.NotificationEvent;
import com.producer.service.NotificationProducerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationProducerService producerService;

    @PostMapping
    public ResponseEntity<NotificationResponse>  sendNotification(@Valid @RequestBody NotificationRequest request){
        log.info("Received notification request for user: {}", request.getUserId());

        //Create event
        NotificationEvent event = producerService.createEvent(
                request.getUserId(),
                request.getType(),
                request.getMessage(),
                request.getPriority()
        );

        //Publish to kafka (aysnc)
        String notificationId = producerService.sendNotification(event);

        //Return immediately (don't wait for actual sending)
        NotificationResponse response = new NotificationResponse(
                notificationId,
                "Notification queued successfully",
                "PENDING"
        );

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health(){
        return ResponseEntity.ok("Producer service is running");
    }
}
