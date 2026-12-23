package com.sportradar.notification.email;

public interface MailClient {

    void deliver(String to, String subject, String body);
}
