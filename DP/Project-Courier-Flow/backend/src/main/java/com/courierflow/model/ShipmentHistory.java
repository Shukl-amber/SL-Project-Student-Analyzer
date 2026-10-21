package com.courierflow.model;

import java.sql.Timestamp;

public class ShipmentHistory {
    private int id;
    private int shipmentId;
    private String oldStatus;
    private String newStatus;
    private Integer changedBy;
    private Timestamp changedAt;

    public ShipmentHistory() {}

    public ShipmentHistory(int id, int shipmentId, String oldStatus, String newStatus, Integer changedBy, Timestamp changedAt) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getShipmentId() { return shipmentId; }
    public void setShipmentId(int shipmentId) { this.shipmentId = shipmentId; }

    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }

    public Integer getChangedBy() { return changedBy; }
    public void setChangedBy(Integer changedBy) { this.changedBy = changedBy; }

    public Timestamp getChangedAt() { return changedAt; }
    public void setChangedAt(Timestamp changedAt) { this.changedAt = changedAt; }
}
