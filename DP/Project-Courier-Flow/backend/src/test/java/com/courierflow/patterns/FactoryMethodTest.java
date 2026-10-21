package com.courierflow.patterns;

import com.courierflow.patterns.factory.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FactoryMethodTest {

    @Test
    @DisplayName("Factory Method: Successfully instantiates UPI, Card, and Cash payment products")
    void testFactoryCreatesCorrectInstances() {
        Payment upi = PaymentFactory.createPayment("UPI");
        assertInstanceOf(UPIPayment.class, upi);
        assertEquals("UPI", upi.getMethodName());

        Payment card = PaymentFactory.createPayment("CARD");
        assertInstanceOf(CardPayment.class, card);
        assertEquals("CARD", card.getMethodName());

        Payment cash = PaymentFactory.createPayment("CASH");
        assertInstanceOf(CashPayment.class, cash);
        assertEquals("CASH", cash.getMethodName());
    }

    @Test
    @DisplayName("Factory Method: Unknown payment method throws IllegalArgumentException")
    void testFactoryThrowsOnUnknownMethod() {
        assertThrows(IllegalArgumentException.class, () -> PaymentFactory.createPayment("BITCOIN"));
        assertThrows(IllegalArgumentException.class, () -> PaymentFactory.createPayment(null));
        assertThrows(IllegalArgumentException.class, () -> PaymentFactory.createPayment(""));
    }

    @Test
    @DisplayName("Factory Method: Process returns successful transaction reference")
    void testPaymentProcessing() {
        Payment upi = PaymentFactory.createPayment("UPI");
        PaymentResult res = upi.process(520.0, "TXN-TEST-123");
        assertTrue(res.isSuccess());
        assertEquals("TXN-TEST-123", res.getTransactionReference());
    }
}
