package com.courierflow.patterns.abstractfactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Provider to look up DeliveryTierFactory families
 */
public class DeliveryTierProvider {

    private static final Map<String, DeliveryTierFactory> factories = new HashMap<>();

    static {
        factories.put("STANDARD", new StandardDeliveryFactory());
        factories.put("EXPRESS", new ExpressDeliveryFactory());
        factories.put("PREMIUM", new PremiumDeliveryFactory());
    }

    public static DeliveryTierFactory getFactory(String tier) {
        if (tier == null || tier.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery tier cannot be empty");
        }
        DeliveryTierFactory factory = factories.get(tier.trim().toUpperCase());
        if (factory == null) {
            throw new IllegalArgumentException("Unsupported delivery tier: " + tier + ". Supported: STANDARD, EXPRESS, PREMIUM");
        }
        return factory;
    }
}
