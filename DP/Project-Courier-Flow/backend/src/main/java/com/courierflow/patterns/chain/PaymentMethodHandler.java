package com.courierflow.patterns.chain;

import java.util.Set;

public class PaymentMethodHandler extends PaymentValidationHandler {

    private static final Set<String> ALLOWED_METHODS = Set.of("UPI", "CARD", "CASH", "COD");

    @Override
    public PaymentValidationResult handle(PaymentValidationRequest request) {
        if (request.getPaymentMethod() == null || request.getPaymentMethod().trim().isEmpty()) {
            return PaymentValidationResult.failure(
                    "PaymentMethodHandler",
                    "Payment method must not be null or empty."
            );
        }

        if (!ALLOWED_METHODS.contains(request.getPaymentMethod().trim().toUpperCase())) {
            return PaymentValidationResult.failure(
                    "PaymentMethodHandler",
                    "Unsupported payment method: " + request.getPaymentMethod() + ". Must be UPI, CARD, or CASH."
            );
        }

        return checkNext(request);
    }
}
