package com.courierflow.patterns;

import com.courierflow.model.Shipment;
import com.courierflow.model.User;
import com.courierflow.patterns.proxy.ShipmentServiceProxy;
import com.courierflow.service.ShipmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class ProxyTest {

    private ShipmentServiceProxy proxy;
    private AtomicBoolean realServiceCalled;

    @BeforeEach
    void setUp() {
        realServiceCalled = new AtomicBoolean(false);
        ShipmentService mockRealService = new ShipmentService() {
            @Override public Shipment createShipment(User requester, Shipment shipment) { return shipment; }
            @Override public Optional<Shipment> getShipmentById(User requester, int shipmentId) { return Optional.empty(); }
            @Override public Optional<Shipment> getShipmentByTrackingNumber(User requester, String trackingNumber) { return Optional.empty(); }
            @Override public List<Shipment> getCustomerShipments(User requester, int customerId) { return Collections.emptyList(); }
            @Override
            public List<Shipment> getAllShipments(User requester, String search, String status) {
                realServiceCalled.set(true);
                return Collections.emptyList();
            }
            @Override
            public boolean updateStatus(User requester, int shipmentId, String newStatus) {
                realServiceCalled.set(true);
                return true;
            }
            @Override
            public Map<String, Integer> getAnalytics(User requester) {
                realServiceCalled.set(true);
                return Collections.emptyMap();
            }
        };

        this.proxy = new ShipmentServiceProxy(mockRealService);
    }

    @Test
    @DisplayName("Proxy: Admin user is permitted to update status and view analytics")
    void testAdminAllowedThroughProxy() {
        User admin = new User(2, "Admin", "admin@courierflow.com", "pass", "123", "ADMIN");

        assertDoesNotThrow(() -> proxy.updateStatus(admin, 1, "IN_TRANSIT"));
        assertTrue(realServiceCalled.get(), "Real service must be invoked for authorized Admin");

        realServiceCalled.set(false);
        assertDoesNotThrow(() -> proxy.getAllShipments(admin, null, null));
        assertTrue(realServiceCalled.get());
    }

    @Test
    @DisplayName("Proxy: Customer user is rejected with SecurityException for administrative operations")
    void testCustomerRejectedByProxy() {
        User customer = new User(1, "Rahul", "rahul@example.com", "pass", "123", "CUSTOMER");

        SecurityException ex1 = assertThrows(SecurityException.class, () -> proxy.updateStatus(customer, 1, "DELIVERED"));
        assertTrue(ex1.getMessage().contains("Access Denied"));
        assertFalse(realServiceCalled.get(), "Real service must not be invoked when Proxy rejects");

        SecurityException ex2 = assertThrows(SecurityException.class, () -> proxy.getAllShipments(customer, null, null));
        assertTrue(ex2.getMessage().contains("Access Denied"));
    }

    @Test
    @DisplayName("Proxy: Anonymous / null user is rejected with SecurityException")
    void testAnonymousRejectedByProxy() {
        assertThrows(SecurityException.class, () -> proxy.updateStatus(null, 1, "DELIVERED"));
        assertThrows(SecurityException.class, () -> proxy.getAllShipments(null, null, null));
    }
}
