package com.sportradar.notification;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class NotificationDispatcher {

    private static final String SENDERS_REQUIRED_MESSAGE = "senders must not be null";
    private static final String SENDER_REQUIRED_MESSAGE = "sender must not be null";
    private static final String CHANNEL_REQUIRED_MESSAGE = "channel must not be null";
    private static final String NOTIFICATION_REQUIRED_MESSAGE = "notification must not be null";
    private static final String DUPLICATE_SENDER_MESSAGE = "Duplicate sender for channel: %s";

    private final Map<NotificationChannel, NotificationSender> sendersByChannel =
            new EnumMap<>(NotificationChannel.class);

    public NotificationDispatcher(List<NotificationSender> senders) {
        Objects.requireNonNull(senders, SENDERS_REQUIRED_MESSAGE);
        senders.forEach(this::register);
    }

    public void dispatch(NotificationChannel channel, Notification notification) {
        Objects.requireNonNull(channel, CHANNEL_REQUIRED_MESSAGE);
        Objects.requireNonNull(notification, NOTIFICATION_REQUIRED_MESSAGE);

        senderFor(channel).send(notification);
    }

    private NotificationSender senderFor(NotificationChannel channel) {
        NotificationSender sender = sendersByChannel.get(channel);
        if (sender == null) {
            throw new UnsupportedNotificationChannelException(channel);
        }
        return sender;
    }

    private void register(NotificationSender sender) {
        Objects.requireNonNull(sender, SENDER_REQUIRED_MESSAGE);
        NotificationSender previous = sendersByChannel.put(sender.channel(), sender);
        if (previous != null) {
            throw new IllegalArgumentException(DUPLICATE_SENDER_MESSAGE.formatted(sender.channel()));
        }
    }
}
