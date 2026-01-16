package com.producer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationRequest {

    @NotBlank(message = "User Id cannot be empty")
    private String userId;

    @NotNull(message = "Notification type is required")
    @Pattern(regexp = "EMAIL|SMS|PUSH",message = "Type must be EMAIL, SMS, or PUSH")
    private String type;

    @NotBlank(message = "Message cannot be empty")
    private String message;

    @NotNull(message = "Priority is required")
    @Pattern(regexp = "HIGH|MEDIUM|LOW", message = "Priority must be HIGH, MEDIUM or LOW")
    private String priority;
}
