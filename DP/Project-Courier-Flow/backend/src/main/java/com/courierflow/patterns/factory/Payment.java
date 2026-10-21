package com.courierflow.patterns.factory;

/**
 * Factory Method Pattern: Product Interface
 */
public interface Payment {
    PaymentResult process(double amount, String reference);
    String getMethodName();
}
