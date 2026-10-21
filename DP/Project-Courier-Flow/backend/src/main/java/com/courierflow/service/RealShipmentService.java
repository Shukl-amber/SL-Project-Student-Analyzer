package com.courierflow.service;

import com.courierflow.model.Shipment;
import com.courierflow.model.User;
import com.courierflow.patterns.abstractfactory.DeliveryTierFactory;
import com.courierflow.patterns.abstractfactory.DeliveryTierProvider;
import com.courierflow.patterns.observer.AdminNotificationObserver;
import com.courierflow.patterns.observer.CustomerNotificationObserver;
import com.courierflow.patterns.observer.ShipmentHistoryObserver;
import com.courierflow.patterns.observer.ShipmentStatusSubject;
import com.courierflow.repository.ShipmentRepository;
import com.courierflow.repository.UserRepository;

import java.util.*;

/**
 * Proxy Pattern: Real Subject (RealShipmentService)
 * Contains the core logistics and shipment operations.
 */
public class RealShipmentService implements ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentStatusSubject statusSubject;

    // Valid status progression mapping
    private static final Map<String, Set<String>> VALID_TRANSITIONS = new HashMap<>();

    static {
        VALID_TRANSITIONS.put("CREATED", Set.of("PAYMENT_PENDING", "CANCELLED"));
        VALID_TRANSITIONS.put("PAYMENT_PENDING", Set.of("PAID", "PAYMENT_FAILED", "CANCELLED"));
        VALID_TRANSITIONS.put("PAID", Set.of("CONFIRMED", "CANCELLED"));
        VALID_TRANSITIONS.put("CONFIRMED", Set.of("ASSIGNED", "CANCELLED"));
        VALID_TRANSITIONS.put("ASSIGNED", Set.of("PICKED_UP", "CANCELLED"));
        VALID_TRANSITIONS.put("PICKED_UP", Set.of("IN_TRANSIT", "RETURNED"));
        VALID_TRANSITIONS.put("IN_TRANSIT", Set.of("OUT_FOR_DELIVERY", "RETURNED", "DELIVERY_FAILED"));
        VALID_TRANSITIONS.put("OUT_FOR_DELIVERY", Set.of("DELIVERED", "DELIVERY_FAILED", "RETURNED"));
        VALID_TRANSITIONS.put("DELIVERY_FAILED", Set.of("OUT_FOR_DELIVERY", "RETURNED"));
        VALID_TRANSITIONS.put("DELIVERED", Collections.emptySet());
        VALID_TRANSITIONS.put("CANCELLED", Collections.emptySet());
        VALID_TRANSITIONS.put("RETURNED", Collections.emptySet());
    }

    public RealShipmentService() {
        this.shipmentRepository = new ShipmentRepository();
        this.statusSubject = new ShipmentStatusSubject();

        // Wire default Observers
        this.statusSubject.attach(new ShipmentHistoryObserver());
        this.statusSubject.attach(new CustomerNotificationObserver(this.shipmentRepository, new UserRepository()));
        this.statusSubject.attach(new AdminNotificationObserver());
    }

    public RealShipmentService(ShipmentRepository shipmentRepository, ShipmentStatusSubject statusSubject) {
        this.shipmentRepository = shipmentRepository;
        this.statusSubject = statusSubject;
    }

    @Override
    public Shipment createShipment(User requester, Shipment shipment) {
        if (shipment.getPackageWeight() <= 0) {
            throw new IllegalArgumentException("Package weight must be greater than 0");
        }
        if (shipment.getSenderAddress() == null || shipment.getSenderAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Sender address is required");
        }
        if (shipment.getReceiverAddress() == null || shipment.getReceiverAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Receiver address is required");
        }

        String tier = shipment.getDeliveryType() != null ? shipment.getDeliveryType() : "STANDARD";
        // Abstract Factory Pattern calculates delivery cost
        DeliveryTierFactory tierFactory = DeliveryTierProvider.getFactory(tier);
        double calculatedCost = tierFactory.createPricing().calculateCost(shipment.getPackageWeight());

        shipment.setDeliveryType(tierFactory.getTierName());
        shipment.setDeliveryCost(calculatedCost);
        shipment.setStatus("PAYMENT_PENDING");

        if (shipment.getTrackingNumber() == null || shipment.getTrackingNumber().trim().isEmpty()) {
            long randomSuffix = 100000 + (long) (Math.random() * 900000);
            shipment.setTrackingNumber("CF" + randomSuffix);
        }

        Shipment saved = shipmentRepository.save(shipment);

        // Record initial history
        statusSubject.notifyObservers(saved.getId(), "CREATED", "PAYMENT_PENDING", requester != null ? requester.getId() : 0);

        return saved;
    }

    @Override
    public Optional<Shipment> getShipmentById(User requester, int shipmentId) {
        return shipmentRepository.findById(shipmentId);
    }

    @Override
    public Optional<Shipment> getShipmentByTrackingNumber(User requester, String trackingNumber) {
        return shipmentRepository.findByTrackingNumber(trackingNumber);
    }

    @Override
    public List<Shipment> getCustomerShipments(User requester, int customerId) {
        return shipmentRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Shipment> getAllShipments(User requester, String search, String status) {
        return shipmentRepository.findAll(search, status);
    }

    @Override
    public boolean updateStatus(User requester, int shipmentId, String newStatus) {
        Optional<Shipment> opt = shipmentRepository.findById(shipmentId);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Shipment #" + shipmentId + " not found.");
        }

        Shipment shipment = opt.get();
        String currentStatus = shipment.getStatus();

        if (currentStatus.equalsIgnoreCase(newStatus)) {
            return true; // No change needed
        }

        Set<String> allowedNext = VALID_TRANSITIONS.get(currentStatus);
        if (allowedNext == null || !allowedNext.contains(newStatus.toUpperCase())) {
            throw new IllegalStateException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }

        boolean updated = shipmentRepository.updateStatus(shipmentId, newStatus.toUpperCase());
        if (updated) {
            // Observer Pattern triggers updates
            int userId = (requester != null) ? requester.getId() : 0;
            statusSubject.notifyObservers(shipmentId, currentStatus, newStatus.toUpperCase(), userId);
        }
        return updated;
    }

    @Override
    public Map<String, Integer> getAnalytics(User requester) {
        return shipmentRepository.getAnalytics();
    }

    public ShipmentStatusSubject getStatusSubject() {
        return statusSubject;
    }
}
