package com.sportradar.notification;

import java.util.Objects;

public record Notification(String recipient, String subject, String body) {

    public Notification {
        Objects.requireNonNull(recipient, "recipient must not be null");
        Objects.requireNonNull(subject, "subject must not be null");
        Objects.requireNonNull(body, "body must not be null");
    }
}
