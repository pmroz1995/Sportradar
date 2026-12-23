package com.sportradar.notification;

import java.util.Objects;

public final class NotificationService {

    private static final String DISPATCHER_REQUIRED_MESSAGE = "dispatcher must not be null";

    private final NotificationDispatcher dispatcher;

    public NotificationService(NotificationDispatcher dispatcher) {
        this.dispatcher = Objects.requireNonNull(dispatcher, DISPATCHER_REQUIRED_MESSAGE);
    }

    public void notify(NotificationChannel channel, Notification notification) {
        dispatcher.dispatch(channel, notification);
    }
}
