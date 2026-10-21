package com.courierflow.patterns.factory;

import java.util.UUID;

public class CashPayment implements Payment {
    @Override
    public PaymentResult process(double amount, String reference) {
        String txnRef = (reference != null && !reference.isEmpty()) ? reference : "TXN-COD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("[CashPayment] Registering Cash-on-Delivery payment authorization for: ₹" + amount + ", Ref: " + txnRef);
        return new PaymentResult(true, txnRef, "Cash-on-Delivery payment registered upon booking.");
    }

    @Override
    public String getMethodName() {
        return "CASH";
    }
}
