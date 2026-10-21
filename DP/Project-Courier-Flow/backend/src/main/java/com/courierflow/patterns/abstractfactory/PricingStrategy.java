package com.courierflow.patterns.abstractfactory;

public interface PricingStrategy {
    double calculateCost(double weightKg);
    double getBasePrice();
    double getRatePerKg();
}
