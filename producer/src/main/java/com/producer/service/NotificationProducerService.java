package com.producer.service;

import com.producer.model.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationProducerService {

    private final KafkaTemplate<String,Object> kafkaTemplate;

    @Value("${notification.kafka.topic}")
    private String topic;

    public String sendNotification(NotificationEvent event){

        try{
            //User userID as key for partition consistency
            String key = event.getUserID();

            // Send asynchronously
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, event);

            // Add callback for logging
            future.whenComplete((result,ex)->{
                if(ex == null){
                    log.info("Notification send successfully: id={}, partition={}, offset={}",
                            event.getNotificationId(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }else{
                    log.error("Failed to send notification: id={}, error={}",
                            event.getNotificationId(), ex.getMessage());
                }
            });

            return event.getNotificationId();

        } catch (Exception e) {
            log.error("Error publishing notification event " , e);
            throw new RuntimeException("Failed to publish notification ", e);
        }
    }

    public NotificationEvent createEvent(String userId,String type,String message,String priority){
        return NotificationEvent.builder()
                .notificationId(UUID.randomUUID().toString())
                .userID(userId)
                .type(type)
                .message(message)
                .priority(priority)
                .timestamp(Instant.now())
                .retryCount(0)
                .build();
    }
}

/**
   What is it? Think of a CompletableFuture as a Tracking Number or a "Promise."

   When you call kafkaTemplate.send(...), Spring does not wait for the message to actually reach the Kafka Broker.
   That would be too slow (network latency). Instead, it immediately returns a CompletableFuture object.
   State 1 (Pending): "I have accepted your request to send this message. I don't know if it succeeded yet."
   State 2 (Completed): "The Broker received it! Here is the receipt."
   State 3 (Failed): "Something went wrong (Network down / Broker down)."

 */
