package com.sportradar.notification.push;

import com.sportradar.notification.Notification;
import com.sportradar.notification.NotificationChannel;
import com.sportradar.notification.NotificationSender;

import java.util.Objects;

public final class PushNotificationSender implements NotificationSender {

    private final PushClient pushClient;

    public PushNotificationSender(PushClient pushClient) {
        this.pushClient = Objects.requireNonNull(pushClient, "pushClient must not be null");
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.PUSH;
    }

    @Override
    public void send(Notification notification) {
        pushClient.push(notification.recipient(), notification.subject(), notification.body());
    }
}
