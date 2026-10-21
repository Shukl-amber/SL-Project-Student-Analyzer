package com.courierflow.patterns.bridge;

import com.courierflow.repository.NotificationRepository;

public class EmailNotificationChannel implements NotificationChannel {

    private final NotificationRepository notificationRepository;

    public EmailNotificationChannel() {
        this.notificationRepository = new NotificationRepository();
    }

    public EmailNotificationChannel(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void send(String recipient, String subject, String message, int shipmentId, int userId) {
        String logLine = "[SMTP MAILER] >>> Dispatched Email to <" + recipient + "> | Subject: [" + subject + "] | Body: \"" + message + "\"";
        System.out.println(logLine);

        // Record in database with EMAIL channel tag for UI verification
        com.courierflow.model.Notification n = new com.courierflow.model.Notification(
                0, shipmentId, userId, message, subject, "EMAIL", false
        );
        notificationRepository.save(n);
    }

    @Override
    public String getChannelName() {
        return "EMAIL";
    }
}
