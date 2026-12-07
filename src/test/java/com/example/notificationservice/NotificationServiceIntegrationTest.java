package com.example.notificationservice;

import com.example.notificationservice.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.notificationservice.dto.UserEvent;
import jakarta.mail.internet.MimeMessage;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.mail.host=localhost",
        "spring.mail.port=3025",
        "spring.mail.username=",
        "spring.mail.password=",
        "spring.mail.properties.mail.smtp.auth=false",
        "spring.mail.properties.mail.smtp.starttls.enable=false",
        "spring.mail.properties.mail.smtp.starttls.required=false",
        "spring.kafka.listener.auto-startup=false"
})
class NotificationServiceIntegrationTest {
    private GreenMail greenMail;
    @Autowired
    private NotificationService notificationService;

    @BeforeEach
    void startMailServer() {
        ServerSetup setup = new ServerSetup(3025, "localhost", ServerSetup.PROTOCOL_SMTP);
        greenMail = new GreenMail(setup);
        greenMail.start();
    }

    @AfterEach
    void stopMailServer() {
        greenMail.stop();
    }

    @Test
    void shouldSendCreateNotification() throws Exception {
        notificationService.sendNotification(
                "user@example.com",
                UserEvent.Operation.CREATE
        );

        assertTrue(greenMail.waitForIncomingEmail(5000, 1));

        MimeMessage[] messages = greenMail.getReceivedMessages();

        assertEquals(1, messages.length);
        assertEquals("user@example.com",
                messages[0].getAllRecipients()[0].toString());
        assertEquals("Создан новый пользователь", messages[0].getSubject());
        assertEquals(
                "Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан.",
                messages[0].getContent().toString().trim()
        );
    }

    @Test
    void shouldSendDeleteNotification() throws Exception {
        notificationService.sendNotification(
                "user@example.com",
                UserEvent.Operation.DELETE
        );

        assertTrue(greenMail.waitForIncomingEmail(5000, 1));

        MimeMessage[] messages = greenMail.getReceivedMessages();

        assertEquals(1, messages.length);
        assertEquals("user@example.com",
                messages[0].getAllRecipients()[0].toString());
        assertEquals("Удален пользователь", messages[0].getSubject());
        assertEquals(
                "Здравствуйте! Ваш аккаунт был удалён.",
                messages[0].getContent().toString().trim()
        );
    }

}
