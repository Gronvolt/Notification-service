package com.example.notificationservice.dto;

public record NotificationRequest(
        String email,
        UserEvent.Operation operation
) {
}
