package com.sportradar.notification.sms;

public interface SmsGateway {

    void transmit(String phoneNumber, String text);
}
