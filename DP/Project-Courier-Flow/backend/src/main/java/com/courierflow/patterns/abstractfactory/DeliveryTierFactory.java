package com.courierflow.patterns.abstractfactory;

/**
 * Abstract Factory Pattern: DeliveryTierFactory
 * Creates a family of related logistics products (Pricing, Tracking, Rules).
 */
public interface DeliveryTierFactory {
    PricingStrategy createPricing();
    TrackingProfile createTracking();
    DeliveryRules createRules();
    String getTierName();
}
