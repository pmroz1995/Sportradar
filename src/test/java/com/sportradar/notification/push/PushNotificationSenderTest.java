package com.sportradar.notification.push;

import com.sportradar.notification.Notification;
import com.sportradar.notification.NotificationChannel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PushNotificationSenderTest {

    @Test
    void shouldHandlePushChannel() {
        // Arrange
        PushNotificationSender sender = new PushNotificationSender((deviceToken, title, message) -> { });

        // Act
        NotificationChannel channel = sender.channel();

        // Assert
        assertThat(channel).isEqualTo(NotificationChannel.PUSH);
    }

    @Test
    void shouldPushNotificationToDeviceToken() {
        // Arrange
        List<String> pushed = new ArrayList<>();
        PushNotificationSender sender = new PushNotificationSender(
                (deviceToken, title, message) -> pushed.add(String.join("|", deviceToken, title, message)));

        // Act
        sender.send(new Notification("device-token-1", "Hello", "Welcome"));

        // Assert
        assertThat(pushed).containsExactly("device-token-1|Hello|Welcome");
    }
}
