package com.courierflow.patterns.factory;

/**
 * Factory Method Pattern: PaymentFactory
 * Creates UPI, Card, or Cash payment objects based on user selection.
 */
public class PaymentFactory {

    public static Payment createPayment(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be null or empty");
        }

        switch (paymentMethod.trim().toUpperCase()) {
            case "UPI":
                return new UPIPayment();
            case "CARD":
                return new CardPayment();
            case "CASH":
            case "COD":
                return new CashPayment();
            default:
                throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod +
                        ". Supported types: UPI, CARD, CASH");
        }
    }
}
