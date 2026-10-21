package com.courierflow.patterns.chain;

public class AmountValidationHandler extends PaymentValidationHandler {

    @Override
    public PaymentValidationResult handle(PaymentValidationRequest request) {
        if (request.getAmount() <= 0) {
            return PaymentValidationResult.failure(
                    "AmountValidationHandler",
                    "Payment amount must be greater than zero (received: " + request.getAmount() + ")"
            );
        }

        if (Math.abs(request.getAmount() - request.getExpectedCost()) > 0.01) {
            return PaymentValidationResult.failure(
                    "AmountValidationHandler",
                    "Payment amount (₹" + request.getAmount() + ") does not match expected shipment cost (₹" + request.getExpectedCost() + ")"
            );
        }

        return checkNext(request);
    }
}
