package com.courierflow.controller;

import com.courierflow.model.Payment;
import com.courierflow.model.User;
import com.courierflow.service.AuthService;
import com.courierflow.service.PaymentService;
import com.courierflow.util.HttpUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PaymentController implements HttpHandler {

    private final PaymentService paymentService;
    private final AuthService authService;

    public PaymentController(AuthService authService) {
        this.paymentService = new PaymentService();
        this.authService = authService;
    }

    public PaymentController(PaymentService paymentService, AuthService authService) {
        this.paymentService = paymentService;
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (HttpUtil.handleOptions(exchange)) return;

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        User requester = authService.getUserFromExchange(exchange).orElse(null);

        try {
            // Process payment: POST /api/payments
            if ("POST".equalsIgnoreCase(method) && (path.endsWith("/payments") || path.endsWith("/payments/"))) {
                handleProcessPayment(exchange, requester);
                return;
            }

            // Get payments by shipment ID: GET /api/payments/shipment/{shipmentId}
            if ("GET".equalsIgnoreCase(method) && path.contains("/shipment/")) {
                int shipmentId = Integer.parseInt(path.substring(path.indexOf("/shipment/") + 10).replaceAll("[^0-9]", ""));
                List<Payment> list = paymentService.getPaymentsByShipmentId(shipmentId);
                HttpUtil.sendJsonResponse(exchange, 200, list);
                return;
            }

            // Get payment by ID: GET /api/payments/{id}
            if ("GET".equalsIgnoreCase(method) && path.matches(".*/api/payments/\\d+/?$")) {
                int id = Integer.parseInt(path.replaceAll("[^0-9]", ""));
                Optional<Payment> opt = paymentService.getPaymentById(id);
                if (opt.isPresent()) {
                    HttpUtil.sendJsonResponse(exchange, 200, opt.get());
                } else {
                    HttpUtil.sendErrorResponse(exchange, 404, "Payment record not found");
                }
                return;
            }

            HttpUtil.sendErrorResponse(exchange, 404, "Endpoint not found: " + path);
        } catch (IllegalArgumentException | IllegalStateException ie) {
            HttpUtil.sendErrorResponse(exchange, 400, ie.getMessage());
        } catch (Exception e) {
            System.err.println("[PaymentController] Error: " + e.getMessage());
            HttpUtil.sendErrorResponse(exchange, 500, "Internal error: " + e.getMessage());
        }
    }

    private void handleProcessPayment(HttpExchange exchange, User requester) throws IOException {
        String body = HttpUtil.readRequestBody(exchange);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();

        int shipmentId = json.get("shipmentId").getAsInt();
        String paymentMethod = json.get("paymentMethod").getAsString();
        double amount = json.get("amount").getAsDouble();

        Payment payment = paymentService.processPayment(requester, shipmentId, paymentMethod, amount);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", "SUCCESS".equalsIgnoreCase(payment.getStatus()));
        resp.put("paymentId", payment.getId());
        resp.put("shipmentId", payment.getShipmentId());
        resp.put("paymentMethod", payment.getPaymentMethod());
        resp.put("amount", payment.getAmount());
        resp.put("status", payment.getStatus());
        resp.put("transactionReference", payment.getTransactionReference());
        HttpUtil.sendJsonResponse(exchange, 200, resp);
    }
}
