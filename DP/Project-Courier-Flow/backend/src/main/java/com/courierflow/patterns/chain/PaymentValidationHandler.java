package com.courierflow.patterns.chain;

/**
 * Chain of Responsibility Pattern: Handler Base Class
 */
public abstract class PaymentValidationHandler {

    protected PaymentValidationHandler next;

    public PaymentValidationHandler setNext(PaymentValidationHandler next) {
        this.next = next;
        return next;
    }

    public abstract PaymentValidationResult handle(PaymentValidationRequest request);

    protected PaymentValidationResult checkNext(PaymentValidationRequest request) {
        if (next == null) {
            return PaymentValidationResult.success();
        }
        return next.handle(request);
    }
}
