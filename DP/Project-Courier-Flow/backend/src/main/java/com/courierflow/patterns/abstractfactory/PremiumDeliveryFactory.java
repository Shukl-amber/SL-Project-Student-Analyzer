package com.courierflow.patterns.abstractfactory;

public class PremiumDeliveryFactory implements DeliveryTierFactory {

    @Override
    public PricingStrategy createPricing() {
        return new PremiumPricing();
    }

    @Override
    public TrackingProfile createTracking() {
        return new PremiumTracking();
    }

    @Override
    public DeliveryRules createRules() {
        return new PremiumDeliveryRules();
    }

    @Override
    public String getTierName() {
        return "PREMIUM";
    }

    // Concrete Products for Premium Family
    public static class PremiumPricing implements PricingStrategy {
        @Override
        public double calculateCost(double weightKg) {
            return getBasePrice() + (weightKg * getRatePerKg());
        }

        @Override public double getBasePrice() { return 250.0; }
        @Override public double getRatePerKg() { return 120.0; }
    }

    public static class PremiumTracking implements TrackingProfile {
        @Override public String getSpeedDescription() { return "Same-Day / Dedicated VIP Courier (Guaranteed)"; }
        @Override public int getUpdateIntervalMinutes() { return 15; }
        @Override public boolean hasLiveGps() { return true; }
    }

    public static class PremiumDeliveryRules implements DeliveryRules {
        @Override public double getMaxWeightKg() { return 15.0; }
        @Override public boolean supportsFragile() { return true; }
        @Override public boolean includesInsurance() { return true; }
        @Override public String getHandlingInstructions() { return "Direct point-to-point courier handoff with tamper-evident seal and full insurance."; }
    }
}
