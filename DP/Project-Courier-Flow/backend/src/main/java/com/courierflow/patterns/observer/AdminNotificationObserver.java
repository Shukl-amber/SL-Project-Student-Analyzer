package com.courierflow.patterns.observer;

import com.courierflow.model.User;
import com.courierflow.patterns.bridge.AppNotificationChannel;
import com.courierflow.patterns.bridge.DeliveryAlertNotification;
import com.courierflow.patterns.bridge.Notification;
import com.courierflow.repository.UserRepository;

import java.util.Optional;

public class AdminNotificationObserver implements ShipmentObserver {

    private final UserRepository userRepository;

    public AdminNotificationObserver() {
        this.userRepository = new UserRepository();
    }

    public AdminNotificationObserver(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void update(int shipmentId, String oldStatus, String newStatus, int changedByUserId) {
        System.out.println("[AdminNotificationObserver] Admin alert triggered: Shipment #" + shipmentId + " changed to " + newStatus);

        // Find Admin user to receive notification
        Optional<User> optAdmin = userRepository.findByEmail("admin@courierflow.com");
        if (optAdmin.isPresent()) {
            User admin = optAdmin.get();
            Notification alert = new DeliveryAlertNotification(new AppNotificationChannel());
            alert.dispatch(admin.getName(), shipmentId, admin.getId(),
                    "Admin Operations Alert",
                    "Shipment #" + shipmentId + " status changed to " + newStatus + " by User #" + changedByUserId);
        }
    }

    @Override
    public String getObserverName() {
        return "AdminNotificationObserver";
    }
}
