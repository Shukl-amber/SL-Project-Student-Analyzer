package com.courierflow.patterns.proxy;

import com.courierflow.model.Shipment;
import com.courierflow.model.User;
import com.courierflow.service.RealShipmentService;
import com.courierflow.service.ShipmentService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Proxy Pattern: ShipmentServiceProxy
 * Controls and protects access to administrative and sensitive operations.
 */
public class ShipmentServiceProxy implements ShipmentService {

    private final ShipmentService realService;

    public ShipmentServiceProxy() {
        this.realService = new RealShipmentService();
    }

    public ShipmentServiceProxy(ShipmentService realService) {
        this.realService = realService;
    }

    private void checkAdminAccess(User user, String operationName) {
        if (user == null) {
            System.err.println("[ShipmentServiceProxy] Denied anonymous call to restricted operation: " + operationName);
            throw new SecurityException("Unauthorized: No user context provided for " + operationName);
        }
        if (!user.isAdmin()) {
            System.err.println("[ShipmentServiceProxy] ACCESS DENIED: User #" + user.getId() +
                    " (" + user.getEmail() + ", role: " + user.getRole() + ") attempted admin operation: " + operationName);
            throw new SecurityException("Access Denied: Operation '" + operationName + "' requires ADMIN role.");
        }
        System.out.println("[ShipmentServiceProxy] Access granted to ADMIN user #" + user.getId() + " for operation: " + operationName);
    }

    @Override
    public Shipment createShipment(User requester, Shipment shipment) {
        if (requester == null) {
            throw new SecurityException("Authentication required to create a shipment.");
        }
        // Customers create shipments for themselves
        shipment.setCustomerId(requester.getId());
        return realService.createShipment(requester, shipment);
    }

    @Override
    public Optional<Shipment> getShipmentById(User requester, int shipmentId) {
        // Public/Authenticated lookup
        return realService.getShipmentById(requester, shipmentId);
    }

    @Override
    public Optional<Shipment> getShipmentByTrackingNumber(User requester, String trackingNumber) {
        // Public tracking allowed for customers & recipients
        return realService.getShipmentByTrackingNumber(requester, trackingNumber);
    }

    @Override
    public List<Shipment> getCustomerShipments(User requester, int customerId) {
        if (requester == null) {
            throw new SecurityException("Authentication required.");
        }
        // Customers can only see their own shipments unless they are Admin
        if (!requester.isAdmin() && requester.getId() != customerId) {
            throw new SecurityException("Access Denied: Cannot view another customer's shipments.");
        }
        return realService.getCustomerShipments(requester, customerId);
    }

    @Override
    public List<Shipment> getAllShipments(User requester, String search, String status) {
        // Restricted operation: ADMIN ONLY
        checkAdminAccess(requester, "getAllShipments");
        return realService.getAllShipments(requester, search, status);
    }

    @Override
    public boolean updateStatus(User requester, int shipmentId, String newStatus) {
        // Restricted operation: ADMIN ONLY
        checkAdminAccess(requester, "updateStatus");
        return realService.updateStatus(requester, shipmentId, newStatus);
    }

    @Override
    public Map<String, Integer> getAnalytics(User requester) {
        // Restricted operation: ADMIN ONLY
        checkAdminAccess(requester, "getAnalytics");
        return realService.getAnalytics(requester);
    }

    public ShipmentService getRealService() {
        return realService;
    }
}
