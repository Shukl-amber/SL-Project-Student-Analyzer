package com.courierflow.patterns.chain;

import com.courierflow.repository.UserRepository;

public class CustomerValidationHandler extends PaymentValidationHandler {

    private final UserRepository userRepository;

    public CustomerValidationHandler() {
        this.userRepository = new UserRepository();
    }

    public CustomerValidationHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public PaymentValidationResult handle(PaymentValidationRequest request) {
        if (request.getCustomerId() <= 0) {
            return PaymentValidationResult.failure(
                    "CustomerValidationHandler",
                    "Invalid customer ID: " + request.getCustomerId()
            );
        }

        if (userRepository.findById(request.getCustomerId()).isEmpty()) {
            return PaymentValidationResult.failure(
                    "CustomerValidationHandler",
                    "Customer with ID " + request.getCustomerId() + " does not exist in system records."
            );
        }

        return checkNext(request);
    }
}
