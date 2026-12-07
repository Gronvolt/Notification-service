package com.example.notificationservice.consumer;

import com.example.notificationservice.dto.UserEvent;
import com.example.notificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventConsumer {
    private final NotificationService notificationService;

    public UserEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "user-events")
    public void consume(UserEvent event) {
        notificationService.sendNotification(
                event.email(),
                event.operation()
        );
    }
}
