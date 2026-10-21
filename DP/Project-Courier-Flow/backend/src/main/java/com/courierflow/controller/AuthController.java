package com.courierflow.controller;

import com.courierflow.model.User;
import com.courierflow.service.AuthService;
import com.courierflow.util.HttpUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AuthController implements HttpHandler {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (HttpUtil.handleOptions(exchange)) return;

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("POST".equalsIgnoreCase(method) && path.endsWith("/login")) {
                handleLogin(exchange);
            } else {
                HttpUtil.sendErrorResponse(exchange, 404, "Endpoint not found: " + path);
            }
        } catch (Exception e) {
            System.err.println("[AuthController] Error handling request: " + e.getMessage());
            HttpUtil.sendErrorResponse(exchange, 500, "Internal server error: " + e.getMessage());
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        String body = HttpUtil.readRequestBody(exchange);
        if (body == null || body.trim().isEmpty()) {
            HttpUtil.sendErrorResponse(exchange, 400, "Missing request body");
            return;
        }

        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        String email = json.has("email") ? json.get("email").getAsString() : null;
        String password = json.has("password") ? json.get("password").getAsString() : null;

        Optional<User> optUser = authService.authenticate(email, password);
        if (optUser.isPresent()) {
            User user = optUser.get();
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("userId", user.getId());
            resp.put("name", user.getName());
            resp.put("email", user.getEmail());
            resp.put("role", user.getRole());
            resp.put("phone", user.getPhone());
            HttpUtil.sendJsonResponse(exchange, 200, resp);
        } else {
            HttpUtil.sendErrorResponse(exchange, 401, "Invalid email or password");
        }
    }
}
