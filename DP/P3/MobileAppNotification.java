package com.example.notification;

public class MobileAppNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("[MOBILE APP NOTIFICATION] " + message);
    }
}
