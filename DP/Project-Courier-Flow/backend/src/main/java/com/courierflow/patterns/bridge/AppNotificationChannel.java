package com.courierflow.patterns.bridge;

import com.courierflow.repository.NotificationRepository;

public class AppNotificationChannel implements NotificationChannel {

    private final NotificationRepository notificationRepository;

    public AppNotificationChannel() {
        this.notificationRepository = new NotificationRepository();
    }

    public AppNotificationChannel(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void send(String recipient, String subject, String message, int shipmentId, int userId) {
        System.out.println("[AppChannel] Delivering in-app notification to User #" + userId + " (" + recipient + "): " + message);
        com.courierflow.model.Notification n = new com.courierflow.model.Notification(
                0, shipmentId, userId, message, subject, "APP", false
        );
        notificationRepository.save(n);
    }

    @Override
    public String getChannelName() {
        return "APP";
    }
}
