package com.example.notification;

public class SMSNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("[SMS NOTIFICATION] " + message);
    }
}
