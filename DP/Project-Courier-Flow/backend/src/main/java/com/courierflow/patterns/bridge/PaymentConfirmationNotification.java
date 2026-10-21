package com.courierflow.patterns.bridge;

public class PaymentConfirmationNotification extends Notification {

    public PaymentConfirmationNotification(NotificationChannel channel) {
        super(channel);
    }

    @Override
    public void dispatch(String recipient, int shipmentId, int userId, String title, String detail) {
        String subject = "Payment Confirmed: " + title;
        String formattedMessage = "Payment successful for Shipment #" + shipmentId + ". " + detail;
        channel.send(recipient, subject, formattedMessage, shipmentId, userId);
    }
}
