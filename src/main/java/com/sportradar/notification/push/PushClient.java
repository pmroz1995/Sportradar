package com.sportradar.notification.push;

public interface PushClient {

    void push(String deviceToken, String title, String message);
}
