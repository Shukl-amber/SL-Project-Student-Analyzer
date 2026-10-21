package com.courierflow.patterns.chain;

public class PaymentValidationResult {
    private boolean valid;
    private String failedHandler;
    private String reason;

    private PaymentValidationResult(boolean valid, String failedHandler, String reason) {
        this.valid = valid;
        this.failedHandler = failedHandler;
        this.reason = reason;
    }

    public static PaymentValidationResult success() {
        return new PaymentValidationResult(true, null, "All payment validations passed successfully.");
    }

    public static PaymentValidationResult failure(String failedHandler, String reason) {
        return new PaymentValidationResult(false, failedHandler, reason);
    }

    public boolean isValid() { return valid; }
    public String getFailedHandler() { return failedHandler; }
    public String getReason() { return reason; }
}
