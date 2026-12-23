package com.sportradar.notification.email;

import com.sportradar.notification.Notification;
import com.sportradar.notification.NotificationChannel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EmailNotificationSenderTest {

    @Test
    void shouldHandleEmailChannel() {
        // Arrange
        EmailNotificationSender sender = new EmailNotificationSender((to, subject, body) -> { });

        // Act
        NotificationChannel channel = sender.channel();

        // Assert
        assertThat(channel).isEqualTo(NotificationChannel.EMAIL);
    }

    @Test
    void shouldDeliverNotificationFieldsThroughMailClient() {
        // Arrange
        List<String> delivered = new ArrayList<>();
        EmailNotificationSender sender = new EmailNotificationSender(
                (to, subject, body) -> delivered.add(String.join("|", to, subject, body)));

        // Act
        sender.send(new Notification("alice@example.com", "Hello", "Welcome"));

        // Assert
        assertThat(delivered).containsExactly("alice@example.com|Hello|Welcome");
    }
}
