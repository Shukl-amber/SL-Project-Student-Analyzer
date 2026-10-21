package com.courierflow.patterns.bridge;

public class ShipmentUpdateNotification extends Notification {

    public ShipmentUpdateNotification(NotificationChannel channel) {
        super(channel);
    }

    @Override
    public void dispatch(String recipient, int shipmentId, int userId, String title, String detail) {
        String subject = "CourierFlow Update: " + title;
        String formattedMessage = "Shipment update for #" + shipmentId + " (" + title + "): " + detail;
        channel.send(recipient, subject, formattedMessage, shipmentId, userId);
    }
}
