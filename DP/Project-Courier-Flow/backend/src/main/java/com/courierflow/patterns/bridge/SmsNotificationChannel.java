package com.courierflow.patterns.bridge;

import com.courierflow.repository.NotificationRepository;

public class SmsNotificationChannel implements NotificationChannel {

    private final NotificationRepository notificationRepository;

    public SmsNotificationChannel() {
        this.notificationRepository = new NotificationRepository();
    }

    public SmsNotificationChannel(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void send(String recipient, String subject, String message, int shipmentId, int userId) {
        String logLine = "[SMS GATEWAY] >>> Dispatched SMS to " + recipient + ": \"" + message + "\"";
        System.out.println(logLine);

        // Also record in database with SMS channel tag for UI verification
        com.courierflow.model.Notification n = new com.courierflow.model.Notification(
                0, shipmentId, userId, message, subject, "SMS", false
        );
        notificationRepository.save(n);
    }

    @Override
    public String getChannelName() {
        return "SMS";
    }
}
