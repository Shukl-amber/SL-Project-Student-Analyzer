package com.courierflow.patterns;

import com.courierflow.patterns.bridge.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class BridgeTest {

    @Test
    @DisplayName("Bridge: Abstraction delegates delivery to decoupled channel implementor")
    void testBridgePatternDecoupling() {
        AtomicBoolean channelInvoked = new AtomicBoolean(false);
        AtomicReference<String> capturedMsg = new AtomicReference<>("");

        NotificationChannel mockChannel = new NotificationChannel() {
            @Override
            public void send(String recipient, String subject, String message, int shipmentId, int userId) {
                channelInvoked.set(true);
                capturedMsg.set(message);
            }

            @Override
            public String getChannelName() {
                return "MOCK";
            }
        };

        Notification shipmentNotification = new ShipmentUpdateNotification(mockChannel);
        shipmentNotification.dispatch("UserTest", 52, 1, "CF100052", "In Transit");

        assertTrue(channelInvoked.get());
        assertTrue(capturedMsg.get().contains("CF100052"));
        assertTrue(capturedMsg.get().contains("In Transit"));
    }

    @Test
    @DisplayName("Bridge: Multiple notification abstractions can use the same channel")
    void testMultipleAbstractionsSingleChannel() {
        AtomicReference<String> channelType = new AtomicReference<>("");

        NotificationChannel trackingChannel = new NotificationChannel() {
            @Override
            public void send(String recipient, String subject, String message, int shipmentId, int userId) {
                channelType.set(subject);
            }

            @Override public String getChannelName() { return "TEST"; }
        };

        Notification pmt = new PaymentConfirmationNotification(trackingChannel);
        pmt.dispatch("User", 1, 1, "Order #1", "Success");
        assertTrue(channelType.get().contains("Payment Confirmed"));

        Notification alert = new DeliveryAlertNotification(trackingChannel);
        alert.dispatch("User", 1, 1, "Order #1", "Out for Delivery");
        assertTrue(channelType.get().contains("Delivery Alert"));
    }
}
