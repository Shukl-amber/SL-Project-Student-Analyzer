package com.courierflow.service;

import com.courierflow.model.Shipment;
import com.courierflow.model.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Proxy Pattern: Service Interface
 */
public interface ShipmentService {
    Shipment createShipment(User requester, Shipment shipment);
    Optional<Shipment> getShipmentById(User requester, int shipmentId);
    Optional<Shipment> getShipmentByTrackingNumber(User requester, String trackingNumber);
    List<Shipment> getCustomerShipments(User requester, int customerId);
    List<Shipment> getAllShipments(User requester, String search, String status); // Admin only
    boolean updateStatus(User requester, int shipmentId, String newStatus);       // Admin only
    Map<String, Integer> getAnalytics(User requester);                           // Admin only
}
