package com.courierflow.patterns.factory;

public class PaymentResult {
    private boolean success;
    private String transactionReference;
    private String message;
    private long timestamp;

    public PaymentResult(boolean success, String transactionReference, String message) {
        this.success = success;
        this.transactionReference = transactionReference;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public boolean isSuccess() { return success; }
    public String getTransactionReference() { return transactionReference; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }
}
