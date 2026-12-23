package com.sportradar.notification;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationServiceTest {

    @Test
    void shouldDeliverNotificationThroughSenderOfRequestedChannel() {
        // Arrange
        RecordingNotificationSender email = new RecordingNotificationSender(NotificationChannel.EMAIL);
        RecordingNotificationSender sms = new RecordingNotificationSender(NotificationChannel.SMS);
        NotificationService service = new NotificationService(new NotificationDispatcher(List.of(email, sms)));
        Notification notification = new Notification("alice@example.com", "Hello", "Welcome");

        // Act
        service.notify(NotificationChannel.EMAIL, notification);

        // Assert
        assertThat(email.sent()).containsExactly(notification);
        assertThat(sms.sent()).isEmpty();
    }

    @Test
    void shouldRejectChannelWithoutRegisteredSender() {
        // Arrange
        NotificationService service = new NotificationService(new NotificationDispatcher(
                List.of(new RecordingNotificationSender(NotificationChannel.EMAIL))));
        Notification notification = new Notification("+48123456789", "Hello", "Welcome");

        // Act & Assert
        assertThatThrownBy(() -> service.notify(NotificationChannel.SMS, notification))
                .isInstanceOf(UnsupportedNotificationChannelException.class)
                .hasMessageContaining(NotificationChannel.SMS.name());
    }

    @Test
    void shouldRejectNullDispatcher() {
        // Act & Assert
        assertThatThrownBy(() -> new NotificationService(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("dispatcher");
    }
}
