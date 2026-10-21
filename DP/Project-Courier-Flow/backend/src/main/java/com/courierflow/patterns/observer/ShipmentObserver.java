package com.courierflow.patterns.observer;

/**
 * Observer Pattern: Observer Interface
 */
public interface ShipmentObserver {
    void update(int shipmentId, String oldStatus, String newStatus, int changedByUserId);
    String getObserverName();
}
