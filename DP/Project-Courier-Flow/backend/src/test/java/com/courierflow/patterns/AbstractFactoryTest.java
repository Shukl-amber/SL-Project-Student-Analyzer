package com.courierflow.patterns;

import com.courierflow.patterns.abstractfactory.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AbstractFactoryTest {

    @Test
    @DisplayName("Abstract Factory: Standard tier creates standard family products and pricing")
    void testStandardFactoryFamily() {
        DeliveryTierFactory factory = DeliveryTierProvider.getFactory("STANDARD");
        assertInstanceOf(StandardDeliveryFactory.class, factory);
        assertEquals("STANDARD", factory.getTierName());

        PricingStrategy pricing = factory.createPricing();
        assertInstanceOf(StandardDeliveryFactory.StandardPricing.class, pricing);
        assertEquals(50.0 + (2.0 * 40.0), pricing.calculateCost(2.0), 0.001);

        TrackingProfile tracking = factory.createTracking();
        assertFalse(tracking.hasLiveGps());

        DeliveryRules rules = factory.createRules();
        assertEquals(30.0, rules.getMaxWeightKg());
    }

    @Test
    @DisplayName("Abstract Factory: Express tier matches specification cost example (4.5kg -> ₹520)")
    void testExpressFactorySpecificationExample() {
        DeliveryTierFactory factory = DeliveryTierProvider.getFactory("EXPRESS");
        assertInstanceOf(ExpressDeliveryFactory.class, factory);

        PricingStrategy pricing = factory.createPricing();
        double cost = pricing.calculateCost(4.5);
        // Base ₹160 + (4.5 * ₹80) = ₹520
        assertEquals(520.0, cost, 0.001, "4.5 kg Express delivery must calculate to exactly ₹520 as per specification");

        TrackingProfile tracking = factory.createTracking();
        assertTrue(tracking.hasLiveGps());
    }

    @Test
    @DisplayName("Abstract Factory: Premium tier creates premium guaranteed family")
    void testPremiumFactoryFamily() {
        DeliveryTierFactory factory = DeliveryTierProvider.getFactory("PREMIUM");
        assertInstanceOf(PremiumDeliveryFactory.class, factory);

        PricingStrategy pricing = factory.createPricing();
        assertEquals(250.0 + (1.0 * 120.0), pricing.calculateCost(1.0), 0.001);

        DeliveryRules rules = factory.createRules();
        assertTrue(rules.includesInsurance());
    }
}
