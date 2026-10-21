package com.courierflow.patterns;

import com.courierflow.model.User;
import com.courierflow.patterns.chain.*;
import com.courierflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ChainOfResponsibilityTest {

    private PaymentValidationHandler chain;

    @BeforeEach
    void setUp() {
        // Mock / Subclass user repository for isolated unit testing
        UserRepository stubRepo = new UserRepository() {
            @Override
            public Optional<User> findById(int id) {
                if (id == 1) {
                    return Optional.of(new User(1, "Rahul", "rahul@example.com", "pass", "9876543210", "CUSTOMER"));
                }
                return Optional.empty();
            }
        };
        this.chain = PaymentValidationChainBuilder.buildStandardChain(stubRepo);
    }

    @Test
    @DisplayName("Chain: Valid payment passes all handlers in sequence")
    void testValidPaymentPassesChain() {
        PaymentValidationRequest req = new PaymentValidationRequest(
                10, 1, 520.0, 520.0, "UPI", "TXN-VALID"
        );
        PaymentValidationResult result = chain.handle(req);
        assertTrue(result.isValid(), "Valid request should pass entire chain");
        assertNull(result.getFailedHandler());
    }

    @Test
    @DisplayName("Chain: Stops and fails at AmountValidationHandler if amount <= 0 or mismatch")
    void testAmountValidationFailure() {
        // Zero amount
        PaymentValidationRequest zeroReq = new PaymentValidationRequest(10, 1, 0.0, 520.0, "UPI", "TXN-ZERO");
        PaymentValidationResult res1 = chain.handle(zeroReq);
        assertFalse(res1.isValid());
        assertEquals("AmountValidationHandler", res1.getFailedHandler());

        // Amount mismatch
        PaymentValidationRequest mismatchReq = new PaymentValidationRequest(10, 1, 400.0, 520.0, "UPI", "TXN-MISMATCH");
        PaymentValidationResult res2 = chain.handle(mismatchReq);
        assertFalse(res2.isValid());
        assertEquals("AmountValidationHandler", res2.getFailedHandler());
    }

    @Test
    @DisplayName("Chain: Stops and fails at CustomerValidationHandler if customer does not exist")
    void testCustomerValidationFailure() {
        PaymentValidationRequest unknownCustomerReq = new PaymentValidationRequest(
                10, 9999, 520.0, 520.0, "UPI", "TXN-BAD-USER"
        );
        PaymentValidationResult res = chain.handle(unknownCustomerReq);
        assertFalse(res.isValid());
        assertEquals("CustomerValidationHandler", res.getFailedHandler());
    }

    @Test
    @DisplayName("Chain: Stops and fails at PaymentMethodHandler if method is unsupported")
    void testPaymentMethodFailure() {
        PaymentValidationRequest badMethodReq = new PaymentValidationRequest(
                10, 1, 520.0, 520.0, "DOGECOIN", "TXN-CRYPTO"
        );
        PaymentValidationResult res = chain.handle(badMethodReq);
        assertFalse(res.isValid());
        assertEquals("PaymentMethodHandler", res.getFailedHandler());
    }

    @Test
    @DisplayName("Chain: Stops and fails at TransactionLimitHandler if amount exceeds method limit")
    void testTransactionLimitFailure() {
        // Cash limit is ₹50,000. Try ₹60,000
        PaymentValidationRequest overLimitCash = new PaymentValidationRequest(
                10, 1, 60000.0, 60000.0, "CASH", "TXN-OVER"
        );
        PaymentValidationResult res = chain.handle(overLimitCash);
        assertFalse(res.isValid());
        assertEquals("TransactionLimitHandler", res.getFailedHandler());
    }
}
