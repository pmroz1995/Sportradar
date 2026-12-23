package com.sportradar.notification;

public final class UnsupportedNotificationChannelException extends RuntimeException {

    private static final String MESSAGE = "No sender registered for channel: %s";

    private final NotificationChannel channel;

    public UnsupportedNotificationChannelException(NotificationChannel channel) {
        super(MESSAGE.formatted(channel));
        this.channel = channel;
    }

    public NotificationChannel channel() {
        return channel;
    }
}
