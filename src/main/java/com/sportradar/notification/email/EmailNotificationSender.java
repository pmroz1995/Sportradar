package com.sportradar.notification.email;

import com.sportradar.notification.Notification;
import com.sportradar.notification.NotificationChannel;
import com.sportradar.notification.NotificationSender;

import java.util.Objects;

public final class EmailNotificationSender implements NotificationSender {

    private final MailClient mailClient;

    public EmailNotificationSender(MailClient mailClient) {
        this.mailClient = Objects.requireNonNull(mailClient, "mailClient must not be null");
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(Notification notification) {
        mailClient.deliver(notification.recipient(), notification.subject(), notification.body());
    }
}
