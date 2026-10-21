package com.courierflow.patterns.factory;

import java.util.UUID;

public class CardPayment implements Payment {
    @Override
    public PaymentResult process(double amount, String reference) {
        String txnRef = (reference != null && !reference.isEmpty()) ? reference : "TXN-CARD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("[CardPayment] Processing Credit/Debit Card transaction for amount: ₹" + amount + ", Ref: " + txnRef);
        return new PaymentResult(true, txnRef, "Card payment authorized and captured successfully.");
    }

    @Override
    public String getMethodName() {
        return "CARD";
    }
}
