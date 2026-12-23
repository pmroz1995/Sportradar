package com.sportradar.notification;

import com.sportradar.notification.email.EmailNotificationSender;
import com.sportradar.notification.email.MailClient;
import com.sportradar.notification.push.PushClient;
import com.sportradar.notification.push.PushNotificationSender;
import com.sportradar.notification.sms.SmsGateway;
import com.sportradar.notification.sms.SmsNotificationSender;

import java.util.List;

public final class NotificationDispatcherFactory {

    private NotificationDispatcherFactory() {
    }

    public static NotificationDispatcher create(MailClient mailClient, SmsGateway smsGateway, PushClient pushClient) {
        return new NotificationDispatcher(List.of(
                new EmailNotificationSender(mailClient),
                new SmsNotificationSender(smsGateway),
                new PushNotificationSender(pushClient)));
    }
}
