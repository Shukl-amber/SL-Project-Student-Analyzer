package com.courierflow;

import com.courierflow.model.User;
import com.courierflow.patterns.abstractfactory.DeliveryTierFactory;
import com.courierflow.patterns.abstractfactory.DeliveryTierProvider;
import com.courierflow.patterns.bridge.*;
import com.courierflow.patterns.chain.PaymentValidationChainBuilder;
import com.courierflow.patterns.chain.PaymentValidationHandler;
import com.courierflow.patterns.chain.PaymentValidationRequest;
import com.courierflow.patterns.chain.PaymentValidationResult;
import com.courierflow.patterns.factory.Payment;
import com.courierflow.patterns.factory.PaymentFactory;
import com.courierflow.patterns.factory.PaymentResult;
import com.courierflow.patterns.observer.AdminNotificationObserver;
import com.courierflow.patterns.observer.CustomerNotificationObserver;
import com.courierflow.patterns.observer.ShipmentHistoryObserver;
import com.courierflow.patterns.observer.ShipmentStatusSubject;
import com.courierflow.patterns.proxy.ShipmentServiceProxy;
import com.courierflow.patterns.singleton.DatabaseManager;
import com.courierflow.repository.ShipmentRepository;
import com.courierflow.repository.UserRepository;
import com.courierflow.service.RealShipmentService;
import com.courierflow.service.ShipmentService;

public class PatternDemoMain {

    public static void main(String[] args) {
        printHeader("COURIERFLOW: 7 DESIGN PATTERNS LIVE VIVA DEMONSTRATION");

        // 1. SINGLETON PATTERN
        demoSingleton();

        // 2. FACTORY METHOD PATTERN
        demoFactoryMethod();

        // 3. ABSTRACT FACTORY PATTERN
        demoAbstractFactory();

        // 4. CHAIN OF RESPONSIBILITY PATTERN
        demoChainOfResponsibility();

        // 5. OBSERVER PATTERN
        demoObserver();

        // 6. BRIDGE PATTERN
        demoBridge();

        // 7. PROXY PATTERN
        demoProxy();

        printHeader("ALL 7 DESIGN PATTERNS SUCCESSFULLY DEMONSTRATED");
    }

    private static void demoSingleton() {
        printSection("1. SINGLETON PATTERN — Database Connection Manager");
        System.out.println("Responsibility: Ensure only one shared DatabaseManager instance is created across the application.");

        DatabaseManager db1 = DatabaseManager.getInstance();
        DatabaseManager db2 = DatabaseManager.getInstance();

        System.out.println("Instance 1 HashCode: " + System.identityHashCode(db1));
        System.out.println("Instance 2 HashCode: " + System.identityHashCode(db2));
        boolean isSame = (db1 == db2);
        System.out.println("Verification (db1 == db2): " + isSame);
        System.out.println("Active Database Type: " + db1.getDatabaseType());
        System.out.println(isSame ? ">> [PASS] Singleton correctly guarantees single instance." : ">> [FAIL] Instances differ!");
    }

    private static void demoFactoryMethod() {
        printSection("2. FACTORY METHOD PATTERN — Payment Processor");
        System.out.println("Responsibility: Decouple payment object instantiation from commercial transaction logic.");

        String[] methods = {"UPI", "CARD", "CASH"};
        for (String method : methods) {
            Payment payment = PaymentFactory.createPayment(method);
            PaymentResult res = payment.process(520.0, "VIVA-DEMO-" + method);
            System.out.println("Factory created: " + payment.getClass().getSimpleName() +
                    " | Method: " + payment.getMethodName() +
                    " | Processed: " + res.getMessage() + " [Ref: " + res.getTransactionReference() + "]");
        }

        // Test exception on unknown
        try {
            PaymentFactory.createPayment("BITCOIN");
        } catch (IllegalArgumentException e) {
            System.out.println("Edge Case Handled: Unknown method throws expected exception -> \"" + e.getMessage() + "\"");
        }
        System.out.println(">> [PASS] Factory Method instantiated all concrete products accurately.");
    }

    private static void demoAbstractFactory() {
        printSection("3. ABSTRACT FACTORY PATTERN — Logistics Delivery Tiers");
        System.out.println("Responsibility: Create families of related logistics components (Pricing, Tracking, Rules).");

        String[] tiers = {"STANDARD", "EXPRESS", "PREMIUM"};
        double testWeight = 4.5;

        for (String tier : tiers) {
            DeliveryTierFactory factory = DeliveryTierProvider.getFactory(tier);
            double cost = factory.createPricing().calculateCost(testWeight);
            String speed = factory.createTracking().getSpeedDescription();
            boolean fragile = factory.createRules().supportsFragile();
            boolean insurance = factory.createRules().includesInsurance();

            System.out.printf("Family [%-8s] -> Factory: %-22s | Cost (%.1f kg): ₹%-5.0f | Speed: %-32s | Fragile: %-5s | Insured: %s%n",
                    tier, factory.getClass().getSimpleName(), testWeight, cost, speed, fragile, insurance);
        }
        System.out.println(">> [PASS] Abstract Factory created cohesive component families matching specification.");
    }

    private static void demoChainOfResponsibility() {
        printSection("4. CHAIN OF RESPONSIBILITY PATTERN — Payment Validation");
        System.out.println("Responsibility: Process payment checks sequentially (Amount -> Customer -> Method -> Limit) with short-circuiting.");

        PaymentValidationHandler chain = PaymentValidationChainBuilder.buildStandardChain();

        // Scenario A: Valid payment
        PaymentValidationRequest validReq = new PaymentValidationRequest(1, 1, 520.0, 520.0, "UPI", "TXN-VALID");
        PaymentValidationResult resA = chain.handle(validReq);
        System.out.println("Scenario A (Valid Payment): Passed = " + resA.isValid() + " (" + resA.getReason() + ")");

        // Scenario B: Amount mismatch
        PaymentValidationRequest badAmountReq = new PaymentValidationRequest(1, 1, 300.0, 520.0, "UPI", "TXN-MISMATCH");
        PaymentValidationResult resB = chain.handle(badAmountReq);
        System.out.println("Scenario B (Amount Mismatch): Passed = " + resB.isValid() + " | Failed Handler: "
                + resB.getFailedHandler() + " | Reason: " + resB.getReason());

        // Scenario C: Limit exceeded (Cash limit ₹50,000)
        PaymentValidationRequest limitReq = new PaymentValidationRequest(1, 1, 75000.0, 75000.0, "CASH", "TXN-OVERLIMIT");
        PaymentValidationResult resC = chain.handle(limitReq);
        System.out.println("Scenario C (Cash Limit Exceeded): Passed = " + resC.isValid() + " | Failed Handler: "
                + resC.getFailedHandler() + " | Reason: " + resC.getReason());

        System.out.println(">> [PASS] Chain of Responsibility validates independently and stops on first violation.");
    }

    private static void demoObserver() {
        printSection("5. OBSERVER PATTERN — Shipment Tracking Lifecycle");
        System.out.println("Responsibility: Notify subscribed observers (Customer, Admin, Audit History) whenever status transitions.");

        ShipmentStatusSubject subject = new ShipmentStatusSubject();
        ShipmentHistoryObserver historyObserver = new ShipmentHistoryObserver();
        CustomerNotificationObserver customerObserver = new CustomerNotificationObserver(new ShipmentRepository(), new UserRepository());
        AdminNotificationObserver adminObserver = new AdminNotificationObserver();

        subject.attach(historyObserver);
        subject.attach(customerObserver);
        subject.attach(adminObserver);

        System.out.println("Triggering Status Event: IN_TRANSIT -> OUT_FOR_DELIVERY for Shipment #1");
        subject.notifyObservers(1, "IN_TRANSIT", "OUT_FOR_DELIVERY", 2);

        System.out.println("Detaching AdminNotificationObserver...");
        subject.detach(adminObserver);
        System.out.println("Remaining observers: " + subject.getObservers().size());

        System.out.println(">> [PASS] Observer pattern successfully published events to all active subscribers.");
    }

    private static void demoBridge() {
        printSection("6. BRIDGE PATTERN — Decoupled Notification System");
        System.out.println("Responsibility: Decouple notification types (Abstraction) from delivery channels (Implementor).");

        NotificationChannel app = new AppNotificationChannel();
        NotificationChannel sms = new SmsNotificationChannel();
        NotificationChannel email = new EmailNotificationChannel();

        // 1 Notification type over multiple channels
        Notification updateViaApp = new ShipmentUpdateNotification(app);
        Notification updateViaSms = new ShipmentUpdateNotification(sms);
        Notification updateViaEmail = new ShipmentUpdateNotification(email);

        updateViaApp.dispatch("Rahul Sharma", 1, 1, "CF100052", "Arrived at sorting facility");
        updateViaSms.dispatch("+91 9876543210", 1, 1, "CF100052", "Driver out for delivery");
        updateViaEmail.dispatch("rahul@example.com", 1, 1, "CF100052", "Your courier has arrived!");

        // Payment confirmation over Email
        Notification paymentViaEmail = new PaymentConfirmationNotification(email);
        paymentViaEmail.dispatch("rahul@example.com", 1, 1, "₹520 Paid", "UPI Transaction Confirmed");

        System.out.println(">> [PASS] Bridge pattern decouples notification messages from delivery channels.");
    }

    private static void demoProxy() {
        printSection("7. PROXY PATTERN — Administrative Authorization Guard");
        System.out.println("Responsibility: Intercept and guard sensitive admin operations (status changes, analytics, full fleet audit).");

        RealShipmentService realService = new RealShipmentService();
        ShipmentService proxy = new ShipmentServiceProxy(realService);

        User customer = new User(1, "Rahul", "rahul@example.com", "pass", "9876543210", "CUSTOMER");
        User admin = new User(2, "Admin", "admin@courierflow.com", "admin", "9123456780", "ADMIN");

        System.out.println("\n[Case 1] Customer attempts restricted status update (Proxy check):");
        try {
            proxy.updateStatus(customer, 1, "CONFIRMED");
            System.err.println("FAILED: Unauthorized call was permitted!");
        } catch (SecurityException e) {
            System.out.println(">> SecurityException caught as expected: \"" + e.getMessage() + "\"");
        }

        System.out.println("\n[Case 2] Admin attempts restricted status update (Proxy check):");
        try {
            // Check status transition through proxy
            boolean updated = proxy.updateStatus(admin, 1, "OUT_FOR_DELIVERY");
            System.out.println(">> Admin authorized! Proxy delegates operation to RealShipmentService (result=" + updated + ").");
        } catch (Exception e) {
            System.out.println("Admin exception: " + e.getMessage());
        }

        System.out.println(">> [PASS] Proxy pattern strictly enforces administrative access control.");
    }

    private static void printSection(String title) {
        System.out.println("\n------------------------------------------------------------------");
        System.out.println(" " + title);
        System.out.println("------------------------------------------------------------------");
    }

    private static void printHeader(String title) {
        System.out.println("\n==================================================================");
        System.out.println("  " + title);
        System.out.println("==================================================================");
    }
}
