package com.courierflow.patterns.chain;

import com.courierflow.repository.UserRepository;

/**
 * Helper to construct the standard payment validation chain
 */
public class PaymentValidationChainBuilder {

    public static PaymentValidationHandler buildStandardChain() {
        return buildStandardChain(new UserRepository());
    }

    public static PaymentValidationHandler buildStandardChain(UserRepository userRepo) {
        PaymentValidationHandler amountHandler = new AmountValidationHandler();
        PaymentValidationHandler customerHandler = new CustomerValidationHandler(userRepo);
        PaymentValidationHandler methodHandler = new PaymentMethodHandler();
        PaymentValidationHandler limitHandler = new TransactionLimitHandler();

        amountHandler.setNext(customerHandler)
                     .setNext(methodHandler)
                     .setNext(limitHandler);

        return amountHandler;
    }
}
