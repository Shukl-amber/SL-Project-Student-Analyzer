package com.courierflow.patterns.bridge;

public class DeliveryAlertNotification extends Notification {

    public DeliveryAlertNotification(NotificationChannel channel) {
        super(channel);
    }

    @Override
    public void dispatch(String recipient, int shipmentId, int userId, String title, String detail) {
        String subject = "Delivery Alert: " + title;
        String formattedMessage = "Courier Alert for Shipment #" + shipmentId + ": " + detail;
        channel.send(recipient, subject, formattedMessage, shipmentId, userId);
    }
}
