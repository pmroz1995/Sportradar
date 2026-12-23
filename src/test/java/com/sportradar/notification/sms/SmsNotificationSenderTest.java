package com.sportradar.notification.sms;

import com.sportradar.notification.Notification;
import com.sportradar.notification.NotificationChannel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SmsNotificationSenderTest {

    @Test
    void shouldHandleSmsChannel() {
        // Arrange
        SmsNotificationSender sender = new SmsNotificationSender((phoneNumber, text) -> { });

        // Act
        NotificationChannel channel = sender.channel();

        // Assert
        assertThat(channel).isEqualTo(NotificationChannel.SMS);
    }

    @Test
    void shouldTransmitBodyToRecipientPhoneNumber() {
        // Arrange
        List<String> transmitted = new ArrayList<>();
        SmsNotificationSender sender = new SmsNotificationSender(
                (phoneNumber, text) -> transmitted.add(String.join("|", phoneNumber, text)));

        // Act
        sender.send(new Notification("+48123456789", "Hello", "Welcome"));

        // Assert
        assertThat(transmitted).containsExactly("+48123456789|Welcome");
    }
}
