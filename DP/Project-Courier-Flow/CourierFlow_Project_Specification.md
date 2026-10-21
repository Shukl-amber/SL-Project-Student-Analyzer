# CourierFlow
## Smart Courier and Shipment Management System

## 1. Project Overview

CourierFlow is a logistics management system that allows customers to create shipments, make payments, receive shipment updates, and track deliveries. Admins can manage shipments, assign deliveries, update shipment status, and monitor operational information.

The project uses **React.js, Java, and MySQL** and demonstrates all seven required design patterns through practical logistics use cases.

### Technology Stack

- Frontend: React.js
- Backend: Java REST API
- Database: MySQL
- Database Access: JDBC
- Communication: REST API using JSON

### Main Users

**Customer**

Can log in, create shipments, select a delivery tier, view the delivery cost, make a payment, track the shipment, and view notifications.

**Admin**

Can log in, view shipments, assign deliveries, update shipment status, view payment information, and manage operational information.

---

# 2. Project Objective

The objective is to build a compact but realistic courier and logistics management system while demonstrating the practical implementation of seven software design patterns.

The system should:

- Allow customers to create shipments.
- Capture sender and receiver details.
- Capture package information.
- Support Standard, Express, and Premium delivery tiers.
- Calculate the shipment cost.
- Support multiple payment methods.
- Validate payments through a sequence of independent checks.
- Persist shipment and payment data in MySQL.
- Track shipments through a controlled lifecycle.
- Notify interested components when shipment status changes.
- Support App, SMS, and Email notification channels.
- Protect administrative operations through authorization.
- Provide a clean React interface.
- Include unit tests for the design patterns and important business logic.

---

# 3. Design Pattern Mapping

CourierFlow uses all seven patterns in meaningful parts of the system.

| Design Pattern | Where It Is Used | Responsibility |
|---|---|---|
| Singleton | Database Manager | Provides one shared database manager instance |
| Factory Method | Payment System | Creates UPI, Card, or Cash payment objects |
| Chain of Responsibility | Payment Validation | Runs independent payment checks in sequence |
| Observer | Shipment Tracking | Notifies subscribed components when shipment status changes |
| Bridge | Notification System | Separates notification type from App, SMS, or Email channel |
| Abstract Factory | Delivery Tiers | Creates related logistics components for Standard, Express, or Premium delivery |
| Proxy | Admin Operations | Controls access to restricted administrative operations |

## Pattern Relationship

The main business flow connects the patterns as follows:

```text
Customer creates shipment
        |
        v
Select delivery tier
        |
        v
Abstract Factory
        |
        v
Calculate delivery cost
        |
        v
Select payment method
        |
        v
Factory Method
        |
        v
Payment Validation Chain
        |
        v
Payment Successful
        |
        v
Shipment Created
        |
        v
Admin updates shipment status
        |
        v
Observer
        |
        v
Notification
        |
        v
Bridge
        |
        +--------> App
        +--------> SMS
        +--------> Email
```

Restricted admin operations pass through the Proxy before reaching the real service.

---

# PHASE 1 — FOUNDATION AND CORE DATA FLOW

## 4. Phase Objective

Build the foundation of the entire application and complete the first vertical slices:

```text
React
  |
  | HTTP / JSON
  v
Java REST API
  |
  v
JDBC
  |
  v
MySQL
```

A vertical slice means the feature should work from the user interface all the way to the database instead of implementing the layers separately.

---

## 5. Project Architecture

```text
+------------------------------------------------------+
|                    REACT FRONTEND                    |
|                                                      |
| Login | Dashboard | Shipment | Payment | Tracking   |
+--------------------------+---------------------------+
                           |
                           | REST / JSON
                           v
+------------------------------------------------------+
|                     JAVA BACKEND                     |
|                                                      |
| Controller -> Service -> Pattern Logic -> Repository|
|                                      |
|                                     JDBC             |
+--------------------------+---------------------------+
                           |
                           v
+------------------------------------------------------+
|                       MYSQL                          |
|                                                      |
| Users | Shipments | Payments | Notifications        |
| Drivers | Shipment History                           |
+------------------------------------------------------+
```

The frontend must never access MySQL directly.

---

## 6. Suggested Backend Structure

```text
backend/
│
├── controller/
│   ├── AuthController.java
│   ├── ShipmentController.java
│   ├── PaymentController.java
│   └── NotificationController.java
│
├── service/
│   ├── AuthService.java
│   ├── ShipmentService.java
│   ├── PaymentService.java
│   └── NotificationService.java
│
├── repository/
│   ├── UserRepository.java
│   ├── ShipmentRepository.java
│   ├── PaymentRepository.java
│   ├── NotificationRepository.java
│   └── DriverRepository.java
│
├── model/
│   ├── User.java
│   ├── Shipment.java
│   ├── Payment.java
│   ├── Notification.java
│   └── Driver.java
│
└── patterns/
    ├── singleton/
    ├── factory/
    ├── abstractfactory/
    ├── chain/
    ├── observer/
    ├── bridge/
    └── proxy/
```

Frontend:

```text
frontend/
│
└── src/
    ├── components/
    │   ├── Navbar.jsx
    │   ├── Sidebar.jsx
    │   ├── ShipmentCard.jsx
    │   ├── StatusBadge.jsx
    │   ├── ShipmentTimeline.jsx
    │   └── Loading.jsx
    │
    ├── pages/
    │   ├── Login.jsx
    │   ├── Dashboard.jsx
    │   ├── CreateShipment.jsx
    │   ├── Payment.jsx
    │   ├── Tracking.jsx
    │   └── AdminDashboard.jsx
    │
    ├── services/
    │   ├── api.js
    │   ├── authService.js
    │   ├── shipmentService.js
    │   └── paymentService.js
    │
    ├── App.jsx
    └── main.jsx
```

---

## 7. Database Design

The initial database can remain compact.

### `users`

```text
id
name
email
password
phone
role
created_at
```

Roles:

```text
CUSTOMER
ADMIN
```

### `shipments`

```text
id
tracking_number
customer_id
sender_name
sender_phone
sender_address
receiver_name
receiver_phone
receiver_address
package_weight
package_type
delivery_type
delivery_cost
status
created_at
updated_at
```

### `payments`

```text
id
shipment_id
payment_method
amount
status
transaction_reference
created_at
```

Payment status:

```text
PENDING
SUCCESS
FAILED
REFUNDED
```

### `notifications`

```text
id
shipment_id
user_id
message
notification_type
is_read
created_at
```

### `drivers`

```text
id
name
phone
vehicle_number
status
```

### `shipment_history`

```text
id
shipment_id
old_status
new_status
changed_by
changed_at
```

The `drivers` and `shipment_history` tables can be treated as stretch functionality if implementation time becomes tight.

---

## 8. Singleton — Database Manager

The Singleton pattern is used for shared database connection management.

```text
ShipmentRepository
PaymentRepository
UserRepository
        |
        v
DatabaseManager
        |
        v
      MySQL
```

The application should obtain the database manager through a single access point.

Conceptual implementation:

```java
public class DatabaseManager {

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        // initialize connection
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
```

### Viva demonstration

```java
DatabaseManager db1 = DatabaseManager.getInstance();
DatabaseManager db2 = DatabaseManager.getInstance();

System.out.println(db1 == db2);
```

Expected:

```text
true
```

### Why Singleton is used

The project needs one shared database manager instead of repeatedly creating separate manager objects.

---

## 9. Authentication Vertical Slice

Build the first complete user journey.

```text
React Login
     |
     | POST /api/auth/login
     v
AuthController
     |
     v
AuthService
     |
     v
UserRepository
     |
     v
MySQL
     |
     v
Login Response
     |
     v
React Dashboard
```

### API

```text
POST /api/auth/login
```

Request:

```json
{
  "email": "user@example.com",
  "password": "password"
}
```

Response:

```json
{
  "success": true,
  "userId": 4,
  "name": "Rahul",
  "role": "CUSTOMER"
}
```

For the mini-project, authentication can remain simple. The important requirement is that admin-only operations are protected.

---

# PHASE 2 — SHIPMENT, DELIVERY TIERS AND PAYMENT

## 10. Phase Objective

Complete the core commercial flow:

```text
Create Shipment
        |
        v
Select Delivery Tier
        |
        v
Calculate Cost
        |
        v
Select Payment
        |
        v
Validate Payment
        |
        v
Payment Success
        |
        v
Shipment Created / Confirmed
```

This phase implements the **Factory Method**, **Abstract Factory**, and **Chain of Responsibility** patterns.

---

## 11. Shipment Creation

The customer enters:

### Sender Information

```text
Name
Phone
Address
```

### Receiver Information

```text
Name
Phone
Address
```

### Package Information

```text
Package Type
Weight
Description
```

### Delivery Information

```text
Standard
Express
Premium
```

The system calculates and displays an estimated price.

Example:

```text
Delivery Type: Express
Weight: 4.5 kg
Estimated Cost: ₹520
```

---

## 12. Abstract Factory — Delivery Tiers

The Abstract Factory is used to represent different delivery tiers.

Each delivery tier can create a family of related logistics components.

```text
                    DeliveryTierFactory
                           |
             +-------------+-------------+
             |             |             |
       StandardFactory ExpressFactory PremiumFactory
             |             |             |
          Pricing        Pricing       Pricing
          Tracking       Tracking      Tracking
          Rules          Rules         Rules
```

Example:

```text
Standard
    StandardPricing
    StandardTracking
    StandardDeliveryRules

Express
    ExpressPricing
    ExpressTracking
    ExpressDeliveryRules

Premium
    PremiumPricing
    PremiumTracking
    PremiumDeliveryRules
```

The customer selects the tier, and the corresponding factory is used.

### Why Abstract Factory is used

Different delivery tiers have multiple related behaviors that should remain consistent with each other.

### Difference from Factory Method

**Factory Method**

```text
PaymentFactory
      |
      +--> UPI
      +--> Card
      +--> Cash
```

It creates a payment object.

**Abstract Factory**

```text
ExpressFactory
      |
      +--> ExpressPricing
      +--> ExpressTracking
      +--> ExpressRules
```

It creates a related family of objects.

---

## 13. Factory Method — Payment

The payment subsystem supports:

```text
UPI
CARD
CASH
```

Structure:

```text
Payment
   |
   +-- UPIPayment
   +-- CardPayment
   +-- CashPayment
```

The factory selects the appropriate implementation.

Conceptually:

```java
Payment payment =
    PaymentFactory.createPayment("UPI");
```

Example interface:

```java
public interface Payment {
    PaymentResult process(double amount);
}
```

### Why Factory Method is used

The rest of the application should not need to know how each payment object is created.

Adding another payment method such as Wallet should require extending the payment system rather than rewriting shipment logic.

---

## 14. Chain of Responsibility — Payment Validation

Payment validation is implemented as a sequence of independent handlers.

```text
Payment Request
      |
      v
Amount Check
      |
      v
Customer Check
      |
      v
Payment Method Check
      |
      v
Transaction Limit Check
      |
      v
Approved
```

Possible handlers:

```text
AmountValidationHandler
CustomerValidationHandler
PaymentMethodHandler
TransactionLimitHandler
```

Example setup:

```java
amountHandler.setNext(customerHandler);
customerHandler.setNext(methodHandler);
methodHandler.setNext(limitHandler);
```

Then:

```java
amountHandler.handle(paymentRequest);
```

### Example failure

```text
Payment Request
      |
      v
Amount Check
      |
      X
Invalid amount
```

The chain stops at the failed handler.

### Why Chain of Responsibility is used

Payment validation contains multiple independent checks. Each check can be implemented and maintained separately.

This avoids a large payment method containing every validation rule.

---

## 15. Payment Data Flow

```text
React Payment Page
        |
        | POST /api/payments
        v
PaymentController
        |
        v
PaymentService
        |
        v
PaymentFactory
        |
        +----> UPI
        +----> Card
        +----> Cash
        |
        v
Validation Chain
        |
        v
Payment Processor
        |
        v
PaymentRepository
        |
        v
MySQL
```

Successful payment:

```text
Payment = SUCCESS
Shipment = PAID
```

Failed payment:

```text
Payment = FAILED
Shipment remains PAYMENT_PENDING
```

---

# PHASE 3 — TRACKING, NOTIFICATIONS AND ADMIN CONTROL

## 16. Phase Objective

Complete the operational side of the platform.

This phase implements:

- Observer
- Bridge
- Proxy
- Shipment lifecycle
- Admin dashboard
- Notifications

---

## 17. Shipment Lifecycle

A shipment should follow a controlled status progression.

```text
CREATED
   |
   v
PAYMENT_PENDING
   |
   v
PAID
   |
   v
CONFIRMED
   |
   v
ASSIGNED
   |
   v
PICKED_UP
   |
   v
IN_TRANSIT
   |
   v
OUT_FOR_DELIVERY
   |
   v
DELIVERED
```

Exceptional statuses:

```text
PAYMENT_FAILED
CANCELLED
DELIVERY_FAILED
RETURNED
```

Invalid transitions should be rejected.

For example:

```text
CREATED -> DELIVERED
```

should not be allowed directly.

---

## 18. Observer — Shipment Status Updates

A shipment acts as the subject.

Interested components subscribe to shipment changes.

```text
                  Shipment
                     |
               Status Changed
                     |
          +----------+----------+
          |                     |
          v                     v
Customer Observer         Admin Observer
          |                     |
          v                     v
Notification              Dashboard update
```

Possible observers:

```text
CustomerNotificationObserver
AdminNotificationObserver
NotificationLogObserver
```

When:

```text
IN_TRANSIT
```

changes to:

```text
OUT_FOR_DELIVERY
```

the observers are notified.

Conceptual interface:

```java
public interface ShipmentObserver {

    void update(
        int shipmentId,
        String newStatus
    );
}
```

### Why Observer is used

Different parts of the system need to react to the same shipment event without tightly coupling the shipment class to every notification or dashboard component.

---

## 19. Bridge — Notification System

Bridge separates the type of notification from the channel through which it is delivered.

Notification types:

```text
Shipment Update
Payment Confirmation
Delivery Alert
```

Channels:

```text
App
SMS
Email
```

Without Bridge, the project could require classes such as:

```text
ShipmentUpdateEmail
ShipmentUpdateSMS
ShipmentUpdateApp

PaymentConfirmationEmail
PaymentConfirmationSMS
PaymentConfirmationApp
```

This creates unnecessary combinations.

Instead:

```text
Notification
      |
      +--------------------+
      |                    |
Shipment Update      Payment Confirmation
      |
      v
Notification Channel
   /       |       \
 App      SMS      Email
```

Example concept:

```java
Notification notification =
    new ShipmentUpdate(
        new EmailChannel()
    );
```

The same notification can use another channel:

```java
Notification notification =
    new ShipmentUpdate(
        new SMSChannel()
    );
```

### Why Bridge is used

Notification content and delivery channel can change independently.

---

## 20. Proxy — Admin Authorization

The Proxy is used to control access to sensitive operations.

```text
Admin Request
      |
      v
ShipmentServiceProxy
      |
      v
Authorization Check
   /            \
Allowed        Rejected
   |
   v
RealShipmentService
```

Example:

```text
Customer
    |
    v
Update Shipment Status
    |
    v
Proxy
    |
    v
403 Unauthorized
```

Admin:

```text
Admin
    |
    v
Update Shipment Status
    |
    v
Proxy
    |
    v
Real Shipment Service
    |
    v
Success
```

Conceptual implementation:

```java
public class ShipmentServiceProxy
        implements ShipmentService {

    private ShipmentService realService;

    public ShipmentServiceProxy(
            ShipmentService realService) {

        this.realService = realService;
    }

    @Override
    public void updateStatus(
            User user,
            int shipmentId,
            String status) {

        if (!user.getRole().equals("ADMIN")) {
            throw new SecurityException(
                "Unauthorized operation"
            );
        }

        realService.updateStatus(
            user,
            shipmentId,
            status
        );
    }
}
```

### Why Proxy is used

It provides controlled access to restricted functionality without changing the real service implementation.

---

## 21. Admin Dashboard

The admin interface should contain:

```text
-------------------------------------------------------
CourierFlow Admin
-------------------------------------------------------
Dashboard
Shipments
Drivers
Payments
Customers
Reports
Logout
-------------------------------------------------------
```

Dashboard cards:

```text
Total Shipments
In Transit
Delivered
Payment Pending
Failed
```

Shipment table:

```text
Tracking No. | Customer | Destination | Status | Payment | Action
```

Admin actions:

```text
View
Assign Driver
Change Status
View History
```

---

## 22. Customer Tracking Screen

The tracking page should provide a clear visual timeline.

```text
CF100052

Nagpur → Ahmedabad

✓ Shipment Created
|
✓ Payment Confirmed
|
✓ Shipment Assigned
|
✓ Picked Up
|
● In Transit
|
○ Out for Delivery
|
○ Delivered
```

The current status should be visually highlighted.

---

## 23. Notification Flow

Complete notification flow:

```text
Admin changes shipment status
          |
          v
Shipment Service
          |
          v
Shipment Subject
          |
          v
Observer Notification
          |
          v
Notification Type
          |
          v
Bridge
          |
      +---+---+---+
      |   |   |   |
     App SMS Email
```

The notification should also be stored in MySQL.

---

# PHASE 4 — TESTING, POLISH AND INDUSTRY FEATURES

## 24. Phase Objective

Complete the project, validate the business logic, improve the UI, and add selected industry-style features only after the main system works.

---

# 25. Unit Testing Requirements

Each design pattern should have explicit tests.

## Singleton Tests

Verify that two calls return the same instance.

```java
assertSame(
    DatabaseManager.getInstance(),
    DatabaseManager.getInstance()
);
```

Expected:

```text
PASS
```

---

## Factory Method Tests

Test:

```text
UPI -> UPIPayment
CARD -> CardPayment
CASH -> CashPayment
```

Also test:

```text
UNKNOWN -> Exception
```

Example:

```java
assertTrue(
    PaymentFactory.createPayment("UPI")
        instanceof UPIPayment
);
```

---

## Abstract Factory Tests

Verify that each delivery tier creates the correct family of components.

```text
StandardFactory
    -> StandardPricing
    -> StandardTracking
    -> StandardRules

ExpressFactory
    -> ExpressPricing
    -> ExpressTracking
    -> ExpressRules

PremiumFactory
    -> PremiumPricing
    -> PremiumTracking
    -> PremiumRules
```

Test that the components belong to the selected family.

---

## Chain of Responsibility Tests

Test valid payment:

```text
Amount ✓
Customer ✓
Method ✓
Limit ✓
SUCCESS
```

Test invalid amount:

```text
Amount ✗
REJECTED
```

Test invalid customer:

```text
Amount ✓
Customer ✗
REJECTED
```

Test transaction limit:

```text
Amount ✓
Customer ✓
Method ✓
Limit ✗
REJECTED
```

The chain should stop when a validation fails.

---

## Observer Tests

Test that:

```text
Shipment status changes
        |
        v
Registered observers receive update
```

Test observer removal:

```text
Observer removed
        |
        v
No notification is generated for that observer
```

---

## Bridge Tests

Verify that the same notification can use multiple channels.

```text
Shipment Update + App
Shipment Update + SMS
Shipment Update + Email
```

Also test:

```text
Payment Confirmation + Email
```

---

## Proxy Tests

Admin operation:

```text
ADMIN -> Allowed
```

Customer operation:

```text
CUSTOMER -> Rejected
```

Unauthenticated request:

```text
NO USER -> Rejected
```

---

# 26. Service Tests

Test:

- Shipment creation
- Invalid weight
- Missing address
- Invalid delivery tier
- Shipment retrieval
- Payment creation
- Payment failure
- Status update
- Invalid status transition
- Unauthorized admin operation

Example invalid transition:

```text
IN_TRANSIT -> DELIVERED
```

should be rejected if the system requires:

```text
IN_TRANSIT -> OUT_FOR_DELIVERY -> DELIVERED
```

---

# 27. Integration Test

At least one complete integration test should cover:

```text
Create Shipment
      |
      v
Save in MySQL
      |
      v
Create Payment
      |
      v
Payment Success
      |
      v
Shipment Paid
      |
      v
Status Update
      |
      v
Notification Created
```

This proves that the major components work together.

---

# 28. Test Case Summary

| ID | Module | Scenario | Expected Result |
|---|---|---|---|
| T01 | Login | Correct credentials | Login successful |
| T02 | Login | Wrong password | Rejected |
| T03 | Shipment | Valid shipment | Created |
| T04 | Shipment | Weight = 0 | Rejected |
| T05 | Factory | UPI selected | UPI object created |
| T06 | Factory | Unknown payment | Exception |
| T07 | Abstract Factory | Express selected | Express family created |
| T08 | Chain | Valid payment | Approved |
| T09 | Chain | Invalid amount | Rejected |
| T10 | Observer | Status updated | Observers notified |
| T11 | Bridge | Email selected | Email channel used |
| T12 | Proxy | Admin request | Allowed |
| T13 | Proxy | Customer admin operation | Rejected |
| T14 | Tracking | Valid tracking number | Shipment displayed |
| T15 | Status | Invalid transition | Rejected |

---

# 29. UI Design

The frontend should look like a small logistics SaaS application.

## Design Principles

- Clean dashboard layout
- Sidebar navigation
- Cards for key numbers
- Tables for shipment data
- Status badges
- Shipment timeline
- Clear primary actions
- Responsive layout
- Minimal animations
- Consistent spacing and typography

Avoid spending excessive time on decorative effects.

---

# 30. Login Screen

```text
+------------------------------------------------+
|                                                |
|                 COURIERFLOW                    |
|          Smart Logistics Management            |
|                                                |
| Email                                          |
| [____________________________]                 |
|                                                |
| Password                                       |
| [____________________________]                 |
|                                                |
| [             LOGIN            ]               |
|                                                |
+------------------------------------------------+
```

Requirements:

- Email validation
- Password validation
- Loading state
- Login error message
- Role-based redirect

---

# 31. Customer Dashboard

```text
+-------------------------------------------------------+
| Welcome, User                                         |
+-------------------------------------------------------+
| Active Shipments | Delivered | Pending Payments      |
|        4         |    12     |        1              |
+-------------------------------------------------------+
| Recent Shipments                                      |
|                                                       |
| Tracking | Destination | Status | Date                |
| CF100052 | Ahmedabad   | Transit| 17 Sep              |
| CF100053 | Delhi       | Delivered                     |
+-------------------------------------------------------+
```

---

# 32. Create Shipment Screen

Sections:

### Sender

Name, phone, address

### Receiver

Name, phone, address

### Package

Package type, weight, description

### Delivery Tier

```text
Standard
Express
Premium
```

Cost summary:

```text
Estimated Delivery Cost

₹520

[ Continue to Payment ]
```

---

# 33. Payment Screen

Show a shipment summary and payment methods.

```text
Shipment Summary
--------------------------
From: Nagpur
To: Ahmedabad
Weight: 4.5 kg
Delivery: Express
Amount: ₹520
--------------------------

( ) UPI
( ) Card
( ) Cash

[ Pay ₹520 ]
```

States:

```text
Processing...
Payment Successful
Payment Failed
```

---

# 34. UI State Requirements

Every major API call should support:

### Loading

```text
Loading shipments...
```

### Success

```text
Shipment created successfully.
```

### Error

```text
Unable to create shipment.
Please verify the entered details.
```

### Empty

```text
No shipments found.
```

### Disabled

Buttons should be disabled while requests are processing to avoid duplicate requests.

---

# 35. REST API

## Authentication

```text
POST /api/auth/login
```

## Shipment

```text
POST /api/shipments
GET /api/shipments/{id}
GET /api/shipments/customer/{customerId}
GET /api/shipments
PUT /api/shipments/{id}/status
```

## Payment

```text
POST /api/payments
GET /api/payments/{id}
GET /api/payments/shipment/{shipmentId}
```

## Notifications

```text
GET /api/notifications/user/{userId}
PUT /api/notifications/{id}/read
```

Optional driver APIs:

```text
GET /api/drivers
POST /api/drivers
PUT /api/drivers/{id}/assign
```

---

# 36. Example Shipment Request

```http
POST /api/shipments
```

```json
{
  "customerId": 10,
  "senderName": "Rahul",
  "senderAddress": "Nagpur",
  "receiverName": "Aman",
  "receiverAddress": "Ahmedabad",
  "weight": 4.5,
  "deliveryType": "EXPRESS"
}
```

Response:

```json
{
  "shipmentId": 52,
  "trackingNumber": "CF100052",
  "amount": 520,
  "status": "PAYMENT_PENDING"
}
```

The frontend can then navigate to:

```text
/payment/52
```

---

# 37. Validation Requirements

## User

- Valid email
- Non-empty password
- Valid phone
- Required fields

## Shipment

- Weight must be greater than zero
- Sender address required
- Receiver address required
- Delivery tier must be supported
- Customer must exist

## Payment

- Amount must be greater than zero
- Shipment must exist
- Payment amount must match shipment amount
- Payment method must be supported
- User must be authorized
- Completed payment cannot be processed again

---

# 38. Security Requirements

For the mini project:

- Do not expose passwords in API responses.
- Use prepared statements.
- Do not concatenate user input directly into SQL.
- Protect admin endpoints.
- Validate input on the backend.
- Do not allow customers to modify restricted fields.
- Keep database credentials out of source-controlled code.
- Return clear authorization errors.

Bad:

```java
String sql =
    "SELECT * FROM users WHERE email = '" + email + "'";
```

Use:

```java
PreparedStatement statement =
    connection.prepareStatement(
        "SELECT * FROM users WHERE email = ?"
    );

statement.setString(1, email);
```

---

# 39. Industry-Level Features

These features can be added after the core application is working.

## Search and Filtering

Search shipments using:

- Tracking number
- Customer
- Status
- Destination

## Driver Assignment

Admin selects an available driver and assigns the shipment.

```text
Shipment
   |
   v
Available Drivers
   |
   v
Select Driver
   |
   v
Assigned
```

## Shipment History

Maintain a complete status history.

```text
Created
17 Sep 09:30

Paid
17 Sep 09:32

Assigned
17 Sep 09:40

In Transit
17 Sep 13:20
```

## Delivery Failure

```text
OUT_FOR_DELIVERY
        |
        v
DELIVERY_FAILED
        |
        +--> Retry Delivery
        |
        +--> Return Shipment
```

## Dashboard Analytics

Display:

- Total shipments
- Active shipments
- Delivered shipments
- Failed deliveries
- Pending payments

## Audit Log

Store:

```text
User
Action
Shipment
Timestamp
```

This provides an operational history for admin changes.

---

# 40. Scope Control

The system should follow this priority:

```text
Working Application
        |
        v
Seven Design Patterns
        |
        v
Database Integration
        |
        v
Testing
        |
        v
UI Polish
        |
        v
Industry Features
```

A complete core workflow is more important than implementing many optional features.

The project should not become a full-scale logistics platform.

Industry-level quality should come from:

- Clear architecture
- Realistic workflow
- Proper validation
- Meaningful design patterns
- Clean UI
- Error handling
- Testing
- Consistent data flow

---

# 41. Four Phase Development Summary

## Phase 1 — Foundation

```text
React
  ↓
Java API
  ↓
JDBC
  ↓
MySQL
```

Build:

- Project setup
- Database
- Models
- Repositories
- Basic REST API
- Login
- Singleton

---

## Phase 2 — Shipment and Payment

```text
Create Shipment
      ↓
Delivery Tier
      ↓
Abstract Factory
      ↓
Cost
      ↓
Payment Factory
      ↓
Validation Chain
      ↓
Payment
```

Build:

- Shipment creation
- Standard / Express / Premium
- Price calculation
- UPI / Card / Cash
- Payment validation
- Payment persistence

---

## Phase 3 — Tracking and Admin

```text
Status Update
      ↓
Observer
      ↓
Notification
      ↓
Bridge
      ↓
App / SMS / Email
```

Build:

- Shipment timeline
- Observer notifications
- Notification channels
- Admin dashboard
- Proxy authorization
- Status management
- Optional driver assignment

---

## Phase 4 — Testing and Polish

Build:

- Unit tests
- Integration test
- Error handling
- Loading states
- Search
- History
- Analytics
- UI polish
- Final demo preparation

---

# 42. End-to-End Demo Flow

The final demonstration should follow one complete scenario.

### Step 1 — Customer Login

```text
Customer logs in
        ↓
Customer Dashboard
```

### Step 2 — Create Shipment

```text
Nagpur → Ahmedabad
4.5 kg
Express
```

### Step 3 — Abstract Factory

The Express factory creates the appropriate:

```text
Pricing
Tracking
Delivery Rules
```

### Step 4 — Price Calculation

```text
Estimated cost = ₹520
```

### Step 5 — Payment

Customer chooses UPI.

```text
PaymentFactory
      ↓
UPIPayment
```

### Step 6 — Validation Chain

```text
Amount
  ↓
Customer
  ↓
Payment Method
  ↓
Transaction Limit
  ↓
Approved
```

### Step 7 — Shipment Confirmation

```text
PAYMENT_PENDING
        ↓
PAID
        ↓
CONFIRMED
```

### Step 8 — Observer

Admin changes:

```text
IN_TRANSIT
        ↓
OUT_FOR_DELIVERY
```

Registered observers are notified.

### Step 9 — Bridge

Notification is delivered through:

```text
App / SMS / Email
```

### Step 10 — Proxy

Customer tries to perform an admin operation.

```text
Proxy
  ↓
Rejected
```

Admin performs the same operation.

```text
Proxy
  ↓
Allowed
  ↓
Real Service
```

### Step 11 — Tracking

Customer sees the updated shipment timeline.

---

# 43. Acceptance Criteria

The project is complete when:

## Functional

- Customer can log in.
- Admin can log in.
- Customer can create a shipment.
- Shipment is stored in MySQL.
- Delivery tier can be selected.
- Cost is calculated.
- Payment method can be selected.
- Payment is validated.
- Payment is stored.
- Shipment status can be updated.
- Customer can track the shipment.
- Notifications are generated.
- Admin operations are protected.

## Design Patterns

All seven patterns must be implemented in actual Java code:

```text
Singleton ✓
Factory Method ✓
Abstract Factory ✓
Chain of Responsibility ✓
Observer ✓
Bridge ✓
Proxy ✓
```

## Testing

Every pattern should have at least one successful test and one relevant failure or edge case where applicable.

## UI

Major screens should provide:

```text
Loading
Success
Error
Empty
Disabled
```

states where relevant.

---

# 44. Team Division

For a three-member group:

## Member 1 — Backend and Design Patterns

Responsible for:

- Java backend
- Database manager
- Repository layer
- Shipment service
- Factory Method
- Abstract Factory
- Chain of Responsibility

## Member 2 — React Frontend

Responsible for:

- React setup
- Login
- Dashboard
- Create Shipment
- Payment screen
- Tracking screen
- UI components

## Member 3 — Integration and Admin

Responsible for:

- Admin dashboard
- Observer
- Bridge
- Proxy
- API integration
- Testing
- Database scripts
- Final integration

All members should understand all seven patterns before the viva.

---

# 45. Final Architecture

```text
                         REACT
                           |
              +------------+------------+
              |                         |
          CUSTOMER                     ADMIN
              |                         |
              +------------+------------+
                           |
                         REST
                           |
                           v
                      CONTROLLERS
                           |
                           v
                        SERVICES
                           |
       +-------------------+-------------------+
       |                   |                   |
       v                   v                   v
  Shipment Logic       Payment Logic      Admin Logic
       |                   |                   |
       |              Factory Method           |
       |                   |                 Proxy
       |             Chain of Responsibility    |
       |                   |                   |
       +-------- Observer--+-------------------+
                    |
                    v
                Notification
                    |
                  Bridge
                    |
          +---------+---------+
          |         |         |
         App       SMS      Email
                    |
                    v
                 Repository
                    |
                  JDBC
                    |
                    v
                  MySQL
                    |
                 Singleton
```

The seven design patterns each have a specific responsibility and participate in a realistic logistics workflow instead of being included only for documentation.

---

# 46. Final Project Definition

**Title:** CourierFlow — Smart Courier and Shipment Management System

**Application Domain:** Transport and Logistics

**Technology:** React.js, Java, MySQL, REST API, JDBC

**Design Patterns:**

1. Singleton — Database management
2. Factory Method — Payment creation
3. Abstract Factory — Delivery tier families
4. Chain of Responsibility — Payment validation
5. Observer — Shipment status notifications
6. Bridge — Notification channels
7. Proxy — Admin authorization

**Core Flow:**

```text
Login
  ↓
Create Shipment
  ↓
Select Delivery Tier
  ↓
Abstract Factory
  ↓
Calculate Cost
  ↓
Payment Factory
  ↓
Validation Chain
  ↓
Payment Success
  ↓
Shipment Tracking
  ↓
Observer
  ↓
Bridge
  ↓
App / SMS / Email
  ↓
Admin Operations through Proxy
```

The core project should remain compact enough for a mini project while demonstrating actual design pattern implementation, persistent data flow, a functional React interface, testing, validation, authorization, and realistic logistics operations.
