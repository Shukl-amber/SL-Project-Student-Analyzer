package com.courierflow.patterns.abstractfactory;

public class StandardDeliveryFactory implements DeliveryTierFactory {

    @Override
    public PricingStrategy createPricing() {
        return new StandardPricing();
    }

    @Override
    public TrackingProfile createTracking() {
        return new StandardTracking();
    }

    @Override
    public DeliveryRules createRules() {
        return new StandardDeliveryRules();
    }

    @Override
    public String getTierName() {
        return "STANDARD";
    }

    // Concrete Products for Standard Family
    public static class StandardPricing implements PricingStrategy {
        @Override
        public double calculateCost(double weightKg) {
            return getBasePrice() + (weightKg * getRatePerKg());
        }

        @Override public double getBasePrice() { return 50.0; }
        @Override public double getRatePerKg() { return 40.0; }
    }

    public static class StandardTracking implements TrackingProfile {
        @Override public String getSpeedDescription() { return "Standard Delivery (3-5 Business Days)"; }
        @Override public int getUpdateIntervalMinutes() { return 240; }
        @Override public boolean hasLiveGps() { return false; }
    }

    public static class StandardDeliveryRules implements DeliveryRules {
        @Override public double getMaxWeightKg() { return 30.0; }
        @Override public boolean supportsFragile() { return false; }
        @Override public boolean includesInsurance() { return false; }
        @Override public String getHandlingInstructions() { return "Standard hub routing with checkpoint-based scans."; }
    }
}
