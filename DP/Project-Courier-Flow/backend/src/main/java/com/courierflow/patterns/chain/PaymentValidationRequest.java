package com.courierflow.patterns.chain;

public class PaymentValidationRequest {
    private int shipmentId;
    private int customerId;
    private double amount;
    private double expectedCost;
    private String paymentMethod;
    private String transactionReference;

    public PaymentValidationRequest(int shipmentId, int customerId, double amount, double expectedCost,
                                  String paymentMethod, String transactionReference) {
        this.shipmentId = shipmentId;
        this.customerId = customerId;
        this.amount = amount;
        this.expectedCost = expectedCost;
        this.paymentMethod = paymentMethod;
        this.transactionReference = transactionReference;
    }

    public int getShipmentId() { return shipmentId; }
    public int getCustomerId() { return customerId; }
    public double getAmount() { return amount; }
    public double getExpectedCost() { return expectedCost; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getTransactionReference() { return transactionReference; }
}
