package com.courierflow;

import com.courierflow.controller.AuthController;
import com.courierflow.controller.NotificationController;
import com.courierflow.controller.PaymentController;
import com.courierflow.controller.ShipmentController;
import com.courierflow.patterns.singleton.DatabaseManager;
import com.courierflow.service.AuthService;
import com.sun.net.httpserver.HttpServer;

import java.io.InputStream;
import java.net.InetSocketAddress;
import java.util.Properties;
import java.util.concurrent.Executors;

public class Main {

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   COURIERFLOW: Smart Courier & Logistics Management System");
        System.out.println("   Demonstrating 7 Software Design Patterns (Pure Java / REST)");
        System.out.println("==================================================================");

        int port = 8080;
        try (InputStream is = Main.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) {
                Properties p = new Properties();
                p.load(is);
                port = Integer.parseInt(p.getProperty("server.port", "8080"));
            }
        } catch (Exception ignored) {}

        // Test singleton database connection
        DatabaseManager db = DatabaseManager.getInstance();
        System.out.println("[Main] Connected via Singleton DatabaseManager: " + db.getDatabaseType());

        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

            AuthService authService = new AuthService();

            // Register REST endpoints
            server.createContext("/api/auth", new AuthController(authService));
            server.createContext("/api/shipments", new ShipmentController(authService));
            server.createContext("/api/payments", new PaymentController(authService));
            server.createContext("/api/notifications", new NotificationController());

            server.setExecutor(Executors.newFixedThreadPool(10));
            server.start();

            System.out.println("[Main] Server successfully started on port " + port);
            System.out.println("[Main] API base URL: http://localhost:" + port + "/api");
            System.out.println("[Main] Default Seed Accounts:");
            System.out.println("       Customer : rahul@example.com / password123");
            System.out.println("       Admin    : admin@courierflow.com / admin123");
            System.out.println("==================================================================");
        } catch (Exception e) {
            System.err.println("[Main] Failed to start HTTP server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
