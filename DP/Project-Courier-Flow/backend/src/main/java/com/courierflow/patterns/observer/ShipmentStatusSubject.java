package com.courierflow.patterns.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer Pattern: Subject Interface & Implementation
 */
public class ShipmentStatusSubject {

    private final List<ShipmentObserver> observers = new ArrayList<>();

    public void attach(ShipmentObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
            System.out.println("[ShipmentStatusSubject] Attached observer: " + observer.getObserverName());
        }
    }

    public void detach(ShipmentObserver observer) {
        if (observer != null && observers.remove(observer)) {
            System.out.println("[ShipmentStatusSubject] Detached observer: " + observer.getObserverName());
        }
    }

    public void notifyObservers(int shipmentId, String oldStatus, String newStatus, int changedByUserId) {
        System.out.println("[ShipmentStatusSubject] Notifying " + observers.size() + " observer(s) of status change: "
                + oldStatus + " -> " + newStatus + " for Shipment #" + shipmentId);
        for (ShipmentObserver observer : observers) {
            try {
                observer.update(shipmentId, oldStatus, newStatus, changedByUserId);
            } catch (Exception e) {
                System.err.println("[ShipmentStatusSubject] Error in observer " + observer.getObserverName() + ": " + e.getMessage());
            }
        }
    }

    public List<ShipmentObserver> getObservers() {
        return new ArrayList<>(observers);
    }
}
