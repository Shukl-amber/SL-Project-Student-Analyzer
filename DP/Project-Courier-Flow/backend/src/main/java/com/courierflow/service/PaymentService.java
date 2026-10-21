package com.courierflow.service;

import com.courierflow.model.Payment;
import com.courierflow.model.Shipment;
import com.courierflow.model.User;
import com.courierflow.patterns.chain.PaymentValidationChainBuilder;
import com.courierflow.patterns.chain.PaymentValidationHandler;
import com.courierflow.patterns.chain.PaymentValidationRequest;
import com.courierflow.patterns.chain.PaymentValidationResult;
import com.courierflow.patterns.factory.PaymentFactory;
import com.courierflow.patterns.factory.PaymentResult;
import com.courierflow.repository.PaymentRepository;
import com.courierflow.repository.ShipmentRepository;

import java.util.List;
import java.util.Optional;

public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ShipmentRepository shipmentRepository;
    private final PaymentValidationHandler validationChain;

    public PaymentService() {
        this.paymentRepository = new PaymentRepository();
        this.shipmentRepository = new ShipmentRepository();
        this.validationChain = PaymentValidationChainBuilder.buildStandardChain();
    }

    public PaymentService(PaymentRepository paymentRepo, ShipmentRepository shipmentRepo, PaymentValidationHandler chain) {
        this.paymentRepository = paymentRepo;
        this.shipmentRepository = shipmentRepo;
        this.validationChain = chain;
    }

    public Payment processPayment(User requester, int shipmentId, String paymentMethod, double amount) {
        Optional<Shipment> optShipment = shipmentRepository.findById(shipmentId);
        if (optShipment.isEmpty()) {
            throw new IllegalArgumentException("Shipment #" + shipmentId + " does not exist.");
        }

        Shipment shipment = optShipment.get();

        if ("PAID".equalsIgnoreCase(shipment.getStatus()) || "DELIVERED".equalsIgnoreCase(shipment.getStatus())) {
            throw new IllegalStateException("Shipment is already paid.");
        }

        int customerId = (requester != null) ? requester.getId() : shipment.getCustomerId();

        // 1. Chain of Responsibility: Validation
        PaymentValidationRequest validationReq = new PaymentValidationRequest(
                shipmentId,
                customerId,
                amount,
                shipment.getDeliveryCost(),
                paymentMethod,
                null
        );

        PaymentValidationResult validationResult = validationChain.handle(validationReq);
        if (!validationResult.isValid()) {
            System.err.println("[PaymentService] Validation failed at " + validationResult.getFailedHandler() +
                    ": " + validationResult.getReason());
            // Record failed payment attempt
            Payment failedPayment = new Payment(0, shipmentId, paymentMethod, amount, "FAILED", "N/A");
            paymentRepository.save(failedPayment);
            throw new IllegalArgumentException("Payment validation failed: " + validationResult.getReason());
        }

        // 2. Factory Method: Create concrete Payment object (UPI, Card, Cash)
        com.courierflow.patterns.factory.Payment paymentStrategy = PaymentFactory.createPayment(paymentMethod);

        // 3. Process the transaction
        PaymentResult processResult = paymentStrategy.process(amount, null);

        // 4. Persist payment
        Payment payment = new Payment(
                0,
                shipmentId,
                paymentStrategy.getMethodName(),
                amount,
                processResult.isSuccess() ? "SUCCESS" : "FAILED",
                processResult.getTransactionReference()
        );

        Payment savedPayment = paymentRepository.save(payment);

        // 5. Update shipment status to PAID
        if (processResult.isSuccess()) {
            shipmentRepository.updateStatus(shipmentId, "PAID");
        }

        return savedPayment;
    }

    public Optional<Payment> getPaymentById(int id) {
        return paymentRepository.findById(id);
    }

    public List<Payment> getPaymentsByShipmentId(int shipmentId) {
        return paymentRepository.findByShipmentId(shipmentId);
    }
}
