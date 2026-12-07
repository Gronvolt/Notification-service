package com.example.notificationservice.service;

import com.example.notificationservice.dto.UserEvent;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final EmailService emailService;

    public NotificationService(EmailService emailService) {
        this.emailService = emailService;
    }

    public void sendNotification(String email, UserEvent.Operation operation) {
        if (operation == UserEvent.Operation.CREATE) {
            emailService.sendEmail(
                    email,
                    "Создан новый пользователь",
                    "Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан."
            );
        } else if (operation == UserEvent.Operation.DELETE) {
            emailService.sendEmail(
                    email,
                    "Удален пользователь",
                    "Здравствуйте! Ваш аккаунт был удалён."
            );
        }
    }
}
