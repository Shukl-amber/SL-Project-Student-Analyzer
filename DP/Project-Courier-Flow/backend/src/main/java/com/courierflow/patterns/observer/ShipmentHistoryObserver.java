package com.courierflow.patterns.observer;

import com.courierflow.model.ShipmentHistory;
import com.courierflow.repository.ShipmentHistoryRepository;

public class ShipmentHistoryObserver implements ShipmentObserver {

    private final ShipmentHistoryRepository historyRepository;

    public ShipmentHistoryObserver() {
        this.historyRepository = new ShipmentHistoryRepository();
    }

    public ShipmentHistoryObserver(ShipmentHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @Override
    public void update(int shipmentId, String oldStatus, String newStatus, int changedByUserId) {
        System.out.println("[ShipmentHistoryObserver] Appending status transition to audit log: "
                + oldStatus + " -> " + newStatus);
        ShipmentHistory history = new ShipmentHistory();
        history.setShipmentId(shipmentId);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedByUserId > 0 ? changedByUserId : null);
        historyRepository.save(history);
    }

    @Override
    public String getObserverName() {
        return "ShipmentHistoryObserver";
    }
}
