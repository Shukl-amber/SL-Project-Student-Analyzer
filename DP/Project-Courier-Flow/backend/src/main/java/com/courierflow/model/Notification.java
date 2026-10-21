package com.courierflow.model;

import java.sql.Timestamp;

public class Notification {
    private int id;
    private int shipmentId;
    private int userId;
    private String message;
    private String notificationType;
    private String channel; // "APP", "SMS", "EMAIL"
    private boolean isRead;
    private Timestamp createdAt;

    public Notification() {}

    public Notification(int id, int shipmentId, int userId, String message, String notificationType, String channel, boolean isRead) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.userId = userId;
        this.message = message;
        this.notificationType = notificationType;
        this.channel = channel;
        this.isRead = isRead;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getShipmentId() { return shipmentId; }
    public void setShipmentId(int shipmentId) { this.shipmentId = shipmentId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getNotificationType() { return notificationType; }
    public void setNotificationType(String notificationType) { this.notificationType = notificationType; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
