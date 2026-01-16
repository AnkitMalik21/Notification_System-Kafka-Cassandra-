package com.consumer.service;


import com.consumer.model.NotificationEvent;
import com.consumer.model.NotificationHistory;
import com.consumer.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationProcessorService {

    private final NotificationRepository repository;

    @Value("{notification.retry.max-attempts}")
    private int maxRetryAttempts;

    public void processNotification(NotificationEvent event){
        log.info("Processing notification: id={}, type={}, user={}",
                event.getNotificationId(), event.getType(), event.getUserId());

        try {
            // Simulate sending notification
            sendNotification(event);

            // Save success to Cassandra
            saveNotificationHistory(event,"SENT", null);

            log.info("Notification sent successfully: id={}", event.getNotificationId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void sendNotification(NotificationEvent event){
        // Simulate sending based on type
        switch (event.getType()){
            case "EMAIL":
                sendEmail(event);
                break;
            case "SMS":
                sendSMS(event);
                break;
            case "PUSH":
                sendPushNotification(event);
                break;
            default:
                log.warn("Unknown notification type: {}",event.getType());
        }
    }

    private void sendEmail(NotificationEvent event){
        // Simulate email sending (later)
        log.info("Sending Email to user {}: {}",event.getUserId(),event.getMessage());

        // Simulation occasional failure for testing
        if(Math.random() < 0.1){
            throw new RuntimeException("Email service temporarily unavailable");
        }

        // Simulate network delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void sendSMS(NotificationEvent event){
        // Simulate SMS sending (in production : call Twilio,AWS SNS)
        log.info("Sending SMS to user {} : {}",event.getUserId(),event.getMessage());

        try {
            Thread.sleep(150);
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    private void sendPushNotification(NotificationEvent event) {
        // Simulate push notification (in production: call Firebase, OneSignal, etc.)
        log.info("🔔 Sending PUSH notification to user {}: {}",
                event.getUserId(), event.getMessage());

        try {
            Thread.sleep(80);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void saveNotificationHistory(NotificationEvent event,String status,String errorMessage){
        NotificationHistory history = NotificationHistory.builder()
                .userId(event.getUserId())
                .notificationTime(event.getTimestamp())
                .notificationId(UUID.fromString(event.getNotificationId()))
                .type(event.getType())
                .message(event.getType())
                .priority(event.getPriority())
                .status(status)
                .retryCount(event.getRetryCount())
                .createdAt(Instant.now())
                .errorMessage(errorMessage)
                .build();

        repository.save(history);
        log.debug("Saved notification history: id={}, status={}",
                event.getNotificationId(),status);
    }


}
