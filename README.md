# Notification Service

Микросервис для отправки email-уведомлений пользователям при создании или удалении аккаунта.

Проект реализован с использованием **Java, Spring Boot, Apache Kafka и Spring Mail**.

## Функциональность

Сервис поддерживает два способа отправки уведомлений:

1. **Через Kafka** — получает события от `user-service` и автоматически отправляет письма пользователям.
2. **Через REST API** — позволяет отправлять уведомления напрямую, без использования Kafka.

### Kafka Consumer

Сервис подписан на Kafka-топик `user-events`.

Получаемое сообщение содержит:
- `operation` — тип операции (`CREATE` или `DELETE`);
- `email` — адрес электронной почты пользователя.

В зависимости от типа операции отправляется соответствующее письмо.

| Операция | Текст уведомления |
|---|---|
| CREATE | Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан. |
| DELETE | Здравствуйте! Ваш аккаунт был удалён. |

### REST API

Для ручной отправки уведомлений предусмотрен endpoint:

`POST /api/v1/notifications`

Пример запроса:

```json
{
  "email": "user@example.com",
  "operation": "CREATE"
}
```

Допустимые значения `operation`:
- `CREATE` — уведомление о создании аккаунта;
- `DELETE` — уведомление об удалении аккаунта.

При успешной отправке возвращается HTTP `200 OK`.

## Технологии

- Java 27
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Kafka
- Apache Kafka
- Spring Mail
- Maven
- JUnit 5
- GreenMail

## Конфигурация

Основные настройки находятся в `application.properties`.

### Kafka

```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=notification-service-group
spring.kafka.consumer.auto-offset-reset=earliest

spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer

spring.kafka.consumer.properties.spring.json.value.default.type=com.example.notificationservice.dto.UserEvent
spring.kafka.consumer.properties.spring.json.trusted.packages=com.example.notificationservice.dto
spring.kafka.consumer.properties.spring.json.use.type.headers=false
```

### SMTP

Для отправки писем используется SMTP-сервер Gmail.

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_PASSWORD}

spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

Для работы сервиса необходимо задать переменные окружения:

- `MAIL_USERNAME` — адрес Gmail;
- `MAIL_PASSWORD` — пароль приложения Gmail.

**Важно:** не храните реальные учётные данные в `application.properties` и не добавляйте их в Git.

## Запуск проекта

### Предварительные требования

- Установленная Java 27.
- Maven.
- Запущенный Kafka Broker.
- Настроенные SMTP-учётные данные.

### Запуск

1. Запустите Kafka Broker.
2. Убедитесь, что Kafka доступна по адресу `localhost:9092`.
3. Установите переменные окружения `MAIL_USERNAME` и `MAIL_PASSWORD`.
4. Запустите приложение:

```bash
mvn spring-boot:run
```

Либо запустите главный класс `NotificationServiceApplication` из IDE.

## Интеграционные тесты

Для проверки отправки писем используется **GreenMail** — тестовый SMTP-сервер.

Тесты проверяют:

- отправку уведомления при создании пользователя;
- отправку уведомления при удалении пользователя;
- корректность email получателя;
- корректность темы письма;
- соответствие текста письма ожидаемому результату.

Для запуска тестов:

```bash
mvn test
```

Тесты используют локальный GreenMail и не требуют подключения к настоящему Gmail.

## Взаимодействие микросервисов

```text
             User Service
                  |
          Create / Delete User
                  |
                  v
             Kafka Broker
             user-events
                  |
                  v
         Notification Service
                  |
           Kafka Consumer
                  |
                  v
          NotificationService
                  |
                  v
              EmailService
                  |
                  v
             SMTP Server
                  |
                  v
             User Email
```

Помимо Kafka Consumer, `Notification Service` предоставляет REST API для непосредственной отправки уведомлений.

## Структура проекта

```text
src
 ├── main
 │   ├── java
 │   │   └── com.example.notificationservice
 │   │       ├── consumer
 │   │       │   └── UserEventConsumer
 │   │       ├── controller
 │   │       │   └── NotificationController
 │   │       ├── dto
 │   │       │   ├── UserEvent
 │   │       │   └── NotificationRequest
 │   │       ├── service
 │   │       │   ├── EmailService
 │   │       │   └── NotificationService
 │   │       └── NotificationServiceApplication
 │   └── resources
 │       └── application.properties
 └── test
     └── java
         └── com.example.notificationservice
             └── NotificationServiceIntegrationTest
```

## Связанный проект

`User Service` — микросервис управления пользователями, который публикует Kafka-события при создании и удалении аккаунтов.

Notification Service получает эти события и отправляет соответствующие email-уведомления.
