package com.courierflow.patterns.abstractfactory;

public interface DeliveryRules {
    double getMaxWeightKg();
    boolean supportsFragile();
    boolean includesInsurance();
    String getHandlingInstructions();
}
