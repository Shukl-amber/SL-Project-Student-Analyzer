package com.courierflow.service;

import com.courierflow.model.Payment;
import com.courierflow.model.Shipment;
import com.courierflow.model.User;
import com.courierflow.patterns.proxy.ShipmentServiceProxy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EndToEndWorkflowTest {

    @Test
    @DisplayName("End-to-End: Full commercial & operational lifecycle with all 7 patterns active")
    void testFullCommercialWorkflow() {
        User customer = new User(1, "Rahul Sharma", "rahul@example.com", "password123", "+91 9876543210", "CUSTOMER");
        User admin = new User(2, "CourierFlow Admin", "admin@courierflow.com", "admin123", "+91 9123456780", "ADMIN");

        ShipmentService shipmentService = new ShipmentServiceProxy();
        PaymentService paymentService = new PaymentService();

        // 1. Create Shipment (Express, 4.5kg -> calculated ₹520 via Abstract Factory)
        Shipment draft = new Shipment();
        draft.setSenderName("Rahul Sharma");
        draft.setSenderPhone("+91 9876543210");
        draft.setSenderAddress("Nagpur, MH");
        draft.setReceiverName("Aman Verma");
        draft.setReceiverPhone("+91 9811223344");
        draft.setReceiverAddress("Ahmedabad, GJ");
        draft.setPackageWeight(4.5);
        draft.setPackageType("Electronics");
        draft.setDeliveryType("EXPRESS");

        Shipment created = shipmentService.createShipment(customer, draft);
        assertNotNull(created.getId());
        assertEquals(520.0, created.getDeliveryCost(), 0.001, "Abstract Factory pricing must yield ₹520 for 4.5kg Express");
        assertEquals("PAYMENT_PENDING", created.getStatus());

        // 2. Process Payment via Factory Method + Chain of Responsibility
        Payment payment = paymentService.processPayment(customer, created.getId(), "UPI", 520.0);
        assertEquals("SUCCESS", payment.getStatus());
        assertEquals("UPI", payment.getPaymentMethod());

        // 3. Verify status updated to PAID
        Shipment paidShipment = shipmentService.getShipmentById(customer, created.getId()).orElseThrow();
        assertEquals("PAID", paidShipment.getStatus());

        // 4. Admin updates status via Proxy -> Observer notifies Bridge channels
        boolean confirmed = shipmentService.updateStatus(admin, paidShipment.getId(), "CONFIRMED");
        assertTrue(confirmed);

        boolean assigned = shipmentService.updateStatus(admin, paidShipment.getId(), "ASSIGNED");
        assertTrue(assigned);

        boolean pickedUp = shipmentService.updateStatus(admin, paidShipment.getId(), "PICKED_UP");
        assertTrue(pickedUp);

        boolean inTransit = shipmentService.updateStatus(admin, paidShipment.getId(), "IN_TRANSIT");
        assertTrue(inTransit);

        // 5. Verify Customer cannot bypass Proxy
        assertThrows(SecurityException.class, () -> shipmentService.updateStatus(customer, paidShipment.getId(), "DELIVERED"));

        // 6. Verify invalid lifecycle jump (e.g. IN_TRANSIT directly to DELIVERED) is rejected
        assertThrows(IllegalStateException.class, () -> shipmentService.updateStatus(admin, paidShipment.getId(), "DELIVERED"));

        // 7. Follow proper progression: IN_TRANSIT -> OUT_FOR_DELIVERY -> DELIVERED
        boolean outForDel = shipmentService.updateStatus(admin, paidShipment.getId(), "OUT_FOR_DELIVERY");
        assertTrue(outForDel);

        boolean delivered = shipmentService.updateStatus(admin, paidShipment.getId(), "DELIVERED");
        assertTrue(delivered);

        Shipment finalShipment = shipmentService.getShipmentById(customer, created.getId()).orElseThrow();
        assertEquals("DELIVERED", finalShipment.getStatus());
    }
}
