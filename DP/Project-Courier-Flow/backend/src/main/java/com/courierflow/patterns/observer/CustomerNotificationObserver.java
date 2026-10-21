package com.courierflow.patterns.observer;

import com.courierflow.model.Shipment;
import com.courierflow.model.User;
import com.courierflow.patterns.bridge.*;
import com.courierflow.repository.ShipmentRepository;
import com.courierflow.repository.UserRepository;

import java.util.Optional;

/**
 * Observer that notifies the Customer using the Bridge Pattern across App, SMS, and Email channels.
 */
public class CustomerNotificationObserver implements ShipmentObserver {

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;

    public CustomerNotificationObserver() {
        this.shipmentRepository = new ShipmentRepository();
        this.userRepository = new UserRepository();
    }

    public CustomerNotificationObserver(ShipmentRepository shipmentRepository, UserRepository userRepository) {
        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void update(int shipmentId, String oldStatus, String newStatus, int changedByUserId) {
        Optional<Shipment> optShipment = shipmentRepository.findById(shipmentId);
        if (optShipment.isEmpty()) return;

        Shipment shipment = optShipment.get();
        Optional<User> optCustomer = userRepository.findById(shipment.getCustomerId());
        if (optCustomer.isEmpty()) return;

        User customer = optCustomer.get();
        String trackingNo = shipment.getTrackingNumber();
        String messageDetail = "Your package (" + trackingNo + ") status updated from " + oldStatus + " to " + newStatus + ".";

        // Dispatch via Bridge Pattern: App Notification
        Notification appNotification = new ShipmentUpdateNotification(new AppNotificationChannel());
        appNotification.dispatch(customer.getName(), shipmentId, customer.getId(), trackingNo, messageDetail);

        // Dispatch via Bridge Pattern: SMS Notification simulation
        if (customer.getPhone() != null && !customer.getPhone().isEmpty()) {
            Notification smsNotification = new ShipmentUpdateNotification(new SmsNotificationChannel());
            smsNotification.dispatch(customer.getPhone(), shipmentId, customer.getId(), trackingNo, messageDetail);
        }

        // Dispatch via Bridge Pattern: Email Notification simulation
        if (customer.getEmail() != null && !customer.getEmail().isEmpty()) {
            Notification emailNotification = new ShipmentUpdateNotification(new EmailNotificationChannel());
            emailNotification.dispatch(customer.getEmail(), shipmentId, customer.getId(), trackingNo, messageDetail);
        }
    }

    @Override
    public String getObserverName() {
        return "CustomerNotificationObserver";
    }
}
