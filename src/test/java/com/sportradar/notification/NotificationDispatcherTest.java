package com.sportradar.notification;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationDispatcherTest {

    @Test
    void shouldDispatchNotificationToSenderOfRequestedChannel() {
        // Arrange
        RecordingNotificationSender email = new RecordingNotificationSender(NotificationChannel.EMAIL);
        RecordingNotificationSender sms = new RecordingNotificationSender(NotificationChannel.SMS);
        NotificationDispatcher dispatcher = new NotificationDispatcher(List.of(email, sms));
        Notification notification = new Notification("alice@example.com", "Hello", "Welcome");

        // Act
        dispatcher.dispatch(NotificationChannel.EMAIL, notification);

        // Assert
        assertThat(email.sent()).containsExactly(notification);
    }

    @Test
    void shouldNotUseSendersOfOtherChannels() {
        // Arrange
        RecordingNotificationSender email = new RecordingNotificationSender(NotificationChannel.EMAIL);
        RecordingNotificationSender sms = new RecordingNotificationSender(NotificationChannel.SMS);
        NotificationDispatcher dispatcher = new NotificationDispatcher(List.of(email, sms));

        // Act
        dispatcher.dispatch(NotificationChannel.EMAIL, new Notification("alice@example.com", "Hello", "Welcome"));

        // Assert
        assertThat(sms.sent()).isEmpty();
    }

    @Test
    void shouldRejectChannelWithoutRegisteredSender() {
        // Arrange
        NotificationDispatcher dispatcher = new NotificationDispatcher(
                List.of(new RecordingNotificationSender(NotificationChannel.EMAIL)));
        Notification notification = new Notification("+48123456789", "Hello", "Welcome");

        // Act & Assert
        assertThatThrownBy(() -> dispatcher.dispatch(NotificationChannel.SMS, notification))
                .isInstanceOf(UnsupportedNotificationChannelException.class)
                .hasMessageContaining(NotificationChannel.SMS.name());
    }

    @Test
    void shouldRejectTwoSendersForTheSameChannel() {
        // Arrange
        List<NotificationSender> senders = List.of(
                new RecordingNotificationSender(NotificationChannel.PUSH),
                new RecordingNotificationSender(NotificationChannel.PUSH));

        // Act & Assert
        assertThatThrownBy(() -> new NotificationDispatcher(senders))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(NotificationChannel.PUSH.name());
    }

    @Test
    void shouldRejectNullSenders() {
        // Act & Assert
        assertThatThrownBy(() -> new NotificationDispatcher(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("senders");
    }

    @Test
    void shouldRejectNullChannel() {
        // Arrange
        NotificationDispatcher dispatcher = new NotificationDispatcher(List.of());
        Notification notification = new Notification("alice@example.com", "Hello", "Welcome");

        // Act & Assert
        assertThatThrownBy(() -> dispatcher.dispatch(null, notification))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("channel");
    }

    @Test
    void shouldRejectNullNotification() {
        // Arrange
        NotificationDispatcher dispatcher = new NotificationDispatcher(
                List.of(new RecordingNotificationSender(NotificationChannel.EMAIL)));

        // Act & Assert
        assertThatThrownBy(() -> dispatcher.dispatch(NotificationChannel.EMAIL, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("notification");
    }
}
