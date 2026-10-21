package com.courierflow.patterns.abstractfactory;

public class ExpressDeliveryFactory implements DeliveryTierFactory {

    @Override
    public PricingStrategy createPricing() {
        return new ExpressPricing();
    }

    @Override
    public TrackingProfile createTracking() {
        return new ExpressTracking();
    }

    @Override
    public DeliveryRules createRules() {
        return new ExpressDeliveryRules();
    }

    @Override
    public String getTierName() {
        return "EXPRESS";
    }

    // Concrete Products for Express Family
    public static class ExpressPricing implements PricingStrategy {
        @Override
        public double calculateCost(double weightKg) {
            return getBasePrice() + (weightKg * getRatePerKg());
        }

        @Override public double getBasePrice() { return 160.0; }
        @Override public double getRatePerKg() { return 80.0; }
    }

    public static class ExpressTracking implements TrackingProfile {
        @Override public String getSpeedDescription() { return "Express Delivery (1-2 Business Days)"; }
        @Override public int getUpdateIntervalMinutes() { return 60; }
        @Override public boolean hasLiveGps() { return true; }
    }

    public static class ExpressDeliveryRules implements DeliveryRules {
        @Override public double getMaxWeightKg() { return 20.0; }
        @Override public boolean supportsFragile() { return true; }
        @Override public boolean includesInsurance() { return true; }
        @Override public String getHandlingInstructions() { return "Priority airline/surface transfer with fragile-safe containers."; }
    }
}
