package com.courierflow.patterns.factory;

import java.util.UUID;

public class UPIPayment implements Payment {
    @Override
    public PaymentResult process(double amount, String reference) {
        String txnRef = (reference != null && !reference.isEmpty()) ? reference : "TXN-UPI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("[UPIPayment] Processing UPI transaction for amount: ₹" + amount + ", Ref: " + txnRef);
        return new PaymentResult(true, txnRef, "UPI payment processed successfully via VPA gateway.");
    }

    @Override
    public String getMethodName() {
        return "UPI";
    }
}
