package com.courierflow.patterns.bridge;

/**
 * Bridge Pattern: Implementor Interface
 * Defines the channel through which notifications are delivered.
 */
public interface NotificationChannel {
    void send(String recipient, String subject, String message, int shipmentId, int userId);
    String getChannelName();
}
