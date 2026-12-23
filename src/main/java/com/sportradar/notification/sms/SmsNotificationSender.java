package com.sportradar.notification.sms;

import com.sportradar.notification.Notification;
import com.sportradar.notification.NotificationChannel;
import com.sportradar.notification.NotificationSender;

import java.util.Objects;

public final class SmsNotificationSender implements NotificationSender {

    private final SmsGateway smsGateway;

    public SmsNotificationSender(SmsGateway smsGateway) {
        this.smsGateway = Objects.requireNonNull(smsGateway, "smsGateway must not be null");
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.SMS;
    }

    @Override
    public void send(Notification notification) {
        smsGateway.transmit(notification.recipient(), notification.body());
    }
}
