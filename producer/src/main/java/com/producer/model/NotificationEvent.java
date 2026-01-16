package com.producer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationEvent {
    private String notificationId;
    private String userID;
    private String type;
    private String message;
    private String priority;
    private Instant timestamp;
    private Integer retryCount;
}
