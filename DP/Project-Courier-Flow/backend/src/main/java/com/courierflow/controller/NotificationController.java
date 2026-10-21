package com.courierflow.controller;

import com.courierflow.model.Notification;
import com.courierflow.repository.NotificationRepository;
import com.courierflow.util.HttpUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationController implements HttpHandler {

    private final NotificationRepository notificationRepository;

    public NotificationController() {
        this.notificationRepository = new NotificationRepository();
    }

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (HttpUtil.handleOptions(exchange)) return;

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            // Get notifications for user: GET /api/notifications/user/{userId}
            if ("GET".equalsIgnoreCase(method) && path.contains("/user/")) {
                int userId = Integer.parseInt(path.substring(path.indexOf("/user/") + 6).replaceAll("[^0-9]", ""));
                List<Notification> list = notificationRepository.findByUserId(userId);
                HttpUtil.sendJsonResponse(exchange, 200, list);
                return;
            }

            // Mark notification as read: PUT /api/notifications/{id}/read
            if ("PUT".equalsIgnoreCase(method) && path.endsWith("/read")) {
                int id = Integer.parseInt(path.replace("/read", "").replaceAll("[^0-9]", ""));
                boolean updated = notificationRepository.markAsRead(id);
                Map<String, Object> resp = new HashMap<>();
                resp.put("success", updated);
                resp.put("id", id);
                HttpUtil.sendJsonResponse(exchange, 200, resp);
                return;
            }

            HttpUtil.sendErrorResponse(exchange, 404, "Endpoint not found: " + path);
        } catch (Exception e) {
            System.err.println("[NotificationController] Error: " + e.getMessage());
            HttpUtil.sendErrorResponse(exchange, 500, "Internal error: " + e.getMessage());
        }
    }
}
