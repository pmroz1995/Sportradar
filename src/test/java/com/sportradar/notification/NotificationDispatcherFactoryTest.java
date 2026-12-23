package com.sportradar.notification;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationDispatcherFactoryTest {

    private static final Notification NOTIFICATION = new Notification("recipient", "Hello", "Welcome");

    @Test
    void shouldCreateDispatcherSupportingEveryChannel() {
        // Arrange
        List<String> calls = new ArrayList<>();
        NotificationDispatcher dispatcher = NotificationDispatcherFactory.create(
                (to, subject, body) -> calls.add("EMAIL"),
                (phoneNumber, text) -> calls.add("SMS"),
                (deviceToken, title, message) -> calls.add("PUSH"));

        // Act
        for (NotificationChannel channel : NotificationChannel.values()) {
            dispatcher.dispatch(channel, NOTIFICATION);
        }

        // Assert
        assertThat(calls).containsExactlyInAnyOrder("EMAIL", "SMS", "PUSH");
    }

    @Test
    void shouldRouteEachChannelToItsOwnClient() {
        // Arrange
        List<String> calls = new ArrayList<>();
        NotificationDispatcher dispatcher = NotificationDispatcherFactory.create(
                (to, subject, body) -> calls.add("EMAIL"),
                (phoneNumber, text) -> calls.add("SMS"),
                (deviceToken, title, message) -> calls.add("PUSH"));

        // Act
        dispatcher.dispatch(NotificationChannel.SMS, NOTIFICATION);

        // Assert
        assertThat(calls).containsExactly("SMS");
    }

    @Test
    void shouldRejectMissingClient() {
        // Act & Assert
        assertThatThrownBy(() -> NotificationDispatcherFactory.create(
                null,
                (phoneNumber, text) -> { },
                (deviceToken, title, message) -> { }))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("mailClient");
    }
}
