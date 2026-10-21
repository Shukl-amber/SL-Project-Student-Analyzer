package com.courierflow.model;

import java.sql.Timestamp;

public class Payment {
    private int id;
    private int shipmentId;
    private String paymentMethod; // "UPI", "CARD", "CASH"
    private double amount;
    private String status; // "PENDING", "SUCCESS", "FAILED", "REFUNDED"
    private String transactionReference;
    private Timestamp createdAt;

    public Payment() {}

    public Payment(int id, int shipmentId, String paymentMethod, double amount, String status, String transactionReference) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.status = status;
        this.transactionReference = transactionReference;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getShipmentId() { return shipmentId; }
    public void setShipmentId(int shipmentId) { this.shipmentId = shipmentId; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
