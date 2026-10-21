package com.courierflow.patterns.bridge;

/**
 * Bridge Pattern: Abstraction
 * Holds a reference to the NotificationChannel implementor.
 */
public abstract class Notification {

    protected final NotificationChannel channel;

    public Notification(NotificationChannel channel) {
        if (channel == null) {
            throw new IllegalArgumentException("Notification channel cannot be null");
        }
        this.channel = channel;
    }

    public abstract void dispatch(String recipient, int shipmentId, int userId, String title, String detail);

    public NotificationChannel getChannel() {
        return channel;
    }
}
