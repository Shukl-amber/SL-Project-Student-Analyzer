package com.courierflow.controller;

import com.courierflow.model.Shipment;
import com.courierflow.model.ShipmentHistory;
import com.courierflow.model.User;
import com.courierflow.patterns.abstractfactory.DeliveryTierFactory;
import com.courierflow.patterns.abstractfactory.DeliveryTierProvider;
import com.courierflow.patterns.proxy.ShipmentServiceProxy;
import com.courierflow.repository.ShipmentHistoryRepository;
import com.courierflow.service.AuthService;
import com.courierflow.service.ShipmentService;
import com.courierflow.util.HttpUtil;
import com.courierflow.util.JsonUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ShipmentController implements HttpHandler {

    private final ShipmentService shipmentService;
    private final AuthService authService;
    private final ShipmentHistoryRepository historyRepository;

    public ShipmentController(AuthService authService) {
        // Enforce Proxy Pattern as access controller
        this.shipmentService = new ShipmentServiceProxy();
        this.authService = authService;
        this.historyRepository = new ShipmentHistoryRepository();
    }

    public ShipmentController(ShipmentService shipmentService, AuthService authService) {
        this.shipmentService = shipmentService;
        this.authService = authService;
        this.historyRepository = new ShipmentHistoryRepository();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (HttpUtil.handleOptions(exchange)) return;

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        User requester = authService.getUserFromExchange(exchange).orElse(null);

        try {
            // Live Price Calculation preview: POST /api/shipments/calculate-cost
            if ("POST".equalsIgnoreCase(method) && path.endsWith("/calculate-cost")) {
                handleCalculateCost(exchange);
                return;
            }

            // Analytics: GET /api/shipments/analytics
            if ("GET".equalsIgnoreCase(method) && path.endsWith("/analytics")) {
                handleGetAnalytics(exchange, requester);
                return;
            }

            // Shipment History: GET /api/shipments/{id}/history
            if ("GET".equalsIgnoreCase(method) && path.matches(".*/api/shipments/\\d+/history/?$")) {
                int shipmentId = extractIdFromRegex(path, "/api/shipments/(\\d+)/history");
                handleGetHistory(exchange, shipmentId);
                return;
            }

            // Status Update: PUT /api/shipments/{id}/status
            if ("PUT".equalsIgnoreCase(method) && path.matches(".*/api/shipments/\\d+/status/?$")) {
                int shipmentId = extractIdFromRegex(path, "/api/shipments/(\\d+)/status");
                handleUpdateStatus(exchange, requester, shipmentId);
                return;
            }

            // Track by Tracking Number: GET /api/shipments/track/{trackingNumber}
            if ("GET".equalsIgnoreCase(method) && path.contains("/track/")) {
                String trackingNumber = path.substring(path.indexOf("/track/") + 7).trim();
                handleTrackByNumber(exchange, requester, trackingNumber);
                return;
            }

            // Customer shipments: GET /api/shipments/customer/{customerId}
            if ("GET".equalsIgnoreCase(method) && path.contains("/customer/")) {
                int customerId = Integer.parseInt(path.substring(path.indexOf("/customer/") + 10).replaceAll("[^0-9]", ""));
                handleGetCustomerShipments(exchange, requester, customerId);
                return;
            }

            // Single shipment by ID: GET /api/shipments/{id}
            if ("GET".equalsIgnoreCase(method) && path.matches(".*/api/shipments/\\d+/?$")) {
                int id = Integer.parseInt(path.replaceAll("[^0-9]", ""));
                handleGetShipmentById(exchange, requester, id);
                return;
            }

            // All shipments (admin listing with query search/status): GET /api/shipments
            if ("GET".equalsIgnoreCase(method) && (path.endsWith("/shipments") || path.endsWith("/shipments/"))) {
                handleGetAllShipments(exchange, requester);
                return;
            }

            // Create shipment: POST /api/shipments
            if ("POST".equalsIgnoreCase(method) && (path.endsWith("/shipments") || path.endsWith("/shipments/"))) {
                handleCreateShipment(exchange, requester);
                return;
            }

            HttpUtil.sendErrorResponse(exchange, 404, "Endpoint not found: " + path);
        } catch (SecurityException se) {
            System.err.println("[ShipmentController] SecurityException caught from Proxy: " + se.getMessage());
            HttpUtil.sendErrorResponse(exchange, 403, se.getMessage());
        } catch (IllegalArgumentException | IllegalStateException ie) {
            HttpUtil.sendErrorResponse(exchange, 400, ie.getMessage());
        } catch (Exception e) {
            System.err.println("[ShipmentController] Error: " + e.getMessage());
            HttpUtil.sendErrorResponse(exchange, 500, "Internal Server Error: " + e.getMessage());
        }
    }

    private void handleCalculateCost(HttpExchange exchange) throws IOException {
        String body = HttpUtil.readRequestBody(exchange);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        double weight = json.has("weight") ? json.get("weight").getAsDouble() : 1.0;
        String tier = json.has("deliveryType") ? json.get("deliveryType").getAsString() : "STANDARD";

        DeliveryTierFactory factory = DeliveryTierProvider.getFactory(tier);
        double cost = factory.createPricing().calculateCost(weight);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("deliveryType", factory.getTierName());
        resp.put("weight", weight);
        resp.put("estimatedCost", cost);
        resp.put("speed", factory.createTracking().getSpeedDescription());
        resp.put("fragileSupported", factory.createRules().supportsFragile());
        resp.put("insuranceIncluded", factory.createRules().includesInsurance());
        HttpUtil.sendJsonResponse(exchange, 200, resp);
    }

    private void handleCreateShipment(HttpExchange exchange, User requester) throws IOException {
        String body = HttpUtil.readRequestBody(exchange);
        Shipment shipment = JsonUtil.fromJson(body, Shipment.class);
        Shipment created = shipmentService.createShipment(requester, shipment);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("shipmentId", created.getId());
        resp.put("trackingNumber", created.getTrackingNumber());
        resp.put("amount", created.getDeliveryCost());
        resp.put("status", created.getStatus());
        resp.put("shipment", created);
        HttpUtil.sendJsonResponse(exchange, 201, resp);
    }

    private void handleUpdateStatus(HttpExchange exchange, User requester, int shipmentId) throws IOException {
        String body = HttpUtil.readRequestBody(exchange);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        String newStatus = json.get("status").getAsString();

        boolean updated = shipmentService.updateStatus(requester, shipmentId, newStatus);
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", updated);
        resp.put("shipmentId", shipmentId);
        resp.put("status", newStatus);
        HttpUtil.sendJsonResponse(exchange, 200, resp);
    }

    private void handleGetShipmentById(HttpExchange exchange, User requester, int id) throws IOException {
        Optional<Shipment> opt = shipmentService.getShipmentById(requester, id);
        if (opt.isPresent()) {
            HttpUtil.sendJsonResponse(exchange, 200, opt.get());
        } else {
            HttpUtil.sendErrorResponse(exchange, 404, "Shipment not found");
        }
    }

    private void handleTrackByNumber(HttpExchange exchange, User requester, String trackingNumber) throws IOException {
        Optional<Shipment> opt = shipmentService.getShipmentByTrackingNumber(requester, trackingNumber);
        if (opt.isPresent()) {
            Shipment s = opt.get();
            List<ShipmentHistory> history = historyRepository.findByShipmentId(s.getId());
            Map<String, Object> resp = new HashMap<>();
            resp.put("shipment", s);
            resp.put("history", history);
            HttpUtil.sendJsonResponse(exchange, 200, resp);
        } else {
            HttpUtil.sendErrorResponse(exchange, 404, "Tracking number '" + trackingNumber + "' not found.");
        }
    }

    private void handleGetCustomerShipments(HttpExchange exchange, User requester, int customerId) throws IOException {
        List<Shipment> list = shipmentService.getCustomerShipments(requester, customerId);
        HttpUtil.sendJsonResponse(exchange, 200, list);
    }

    private void handleGetAllShipments(HttpExchange exchange, User requester) throws IOException {
        Map<String, String> q = HttpUtil.parseQueryParams(exchange.getRequestURI().getQuery());
        String search = q.get("search");
        String status = q.get("status");
        List<Shipment> list = shipmentService.getAllShipments(requester, search, status);
        HttpUtil.sendJsonResponse(exchange, 200, list);
    }

    private void handleGetAnalytics(HttpExchange exchange, User requester) throws IOException {
        Map<String, Integer> stats = shipmentService.getAnalytics(requester);
        HttpUtil.sendJsonResponse(exchange, 200, stats);
    }

    private void handleGetHistory(HttpExchange exchange, int shipmentId) throws IOException {
        List<ShipmentHistory> history = historyRepository.findByShipmentId(shipmentId);
        HttpUtil.sendJsonResponse(exchange, 200, history);
    }

    private int extractIdFromRegex(String path, String regex) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(path);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 0;
    }
}
