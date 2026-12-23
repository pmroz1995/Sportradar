package com.sportradar.notification;

import java.util.ArrayList;
import java.util.List;

final class RecordingNotificationSender implements NotificationSender {

    private final NotificationChannel channel;
    private final List<Notification> sent = new ArrayList<>();

    RecordingNotificationSender(NotificationChannel channel) {
        this.channel = channel;
    }

    @Override
    public NotificationChannel channel() {
        return channel;
    }

    @Override
    public void send(Notification notification) {
        sent.add(notification);
    }

    List<Notification> sent() {
        return List.copyOf(sent);
    }
}
