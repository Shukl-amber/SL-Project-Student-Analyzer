package com.courierflow.patterns.chain;

public class TransactionLimitHandler extends PaymentValidationHandler {

    private static final double CASH_MAX_LIMIT = 50000.0;
    private static final double UPI_MAX_LIMIT = 100000.0;
    private static final double CARD_MAX_LIMIT = 200000.0;

    @Override
    public PaymentValidationResult handle(PaymentValidationRequest request) {
        String method = request.getPaymentMethod().trim().toUpperCase();
        double amount = request.getAmount();

        if (("CASH".equals(method) || "COD".equals(method)) && amount > CASH_MAX_LIMIT) {
            return PaymentValidationResult.failure(
                    "TransactionLimitHandler",
                    "Cash-on-Delivery cannot exceed limit of ₹" + CASH_MAX_LIMIT + " (requested: ₹" + amount + ")"
            );
        }

        if ("UPI".equals(method) && amount > UPI_MAX_LIMIT) {
            return PaymentValidationResult.failure(
                    "TransactionLimitHandler",
                    "Single UPI transaction cannot exceed limit of ₹" + UPI_MAX_LIMIT + " (requested: ₹" + amount + ")"
            );
        }

        if ("CARD".equals(method) && amount > CARD_MAX_LIMIT) {
            return PaymentValidationResult.failure(
                    "TransactionLimitHandler",
                    "Card transaction limit exceeded. Maximum single transaction: ₹" + CARD_MAX_LIMIT
            );
        }

        return checkNext(request);
    }
}
