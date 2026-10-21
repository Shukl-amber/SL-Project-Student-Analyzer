package com.courierflow.patterns.singleton;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Singleton Pattern: DatabaseManager
 * Ensures a single shared database manager instance across the entire application.
 */
public class DatabaseManager {

    private static volatile DatabaseManager instance;
    private Connection connection;
    private String databaseType = "UNKNOWN";

    // Private constructor prevents direct instantiation
    private DatabaseManager() {
        initializeConnection();
    }

    /**
     * Thread-safe double-checked locking Singleton accessor
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }

    private void initializeConnection() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (Exception e) {
            System.err.println("[DatabaseManager] Could not load application.properties: " + e.getMessage());
        }

        String mysqlUrl = props.getProperty("db.url", "jdbc:mysql://localhost:3306/courierflow?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String mysqlUser = props.getProperty("db.user", "root");
        String mysqlPass = props.getProperty("db.password", "root");

        // Try primary MySQL first
        try {
            Class.forName(props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
            this.connection = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPass);
            this.databaseType = "MySQL";
            System.out.println("[DatabaseManager] Successfully connected to primary MySQL database.");
            return;
        } catch (Exception e) {
            System.out.println("[DatabaseManager] MySQL connection unavailable (" + e.getMessage() + ").");
        }

        // Graceful fallback to H2 in-memory database for offline viva / zero-config evaluation
        String fallbackEnabled = props.getProperty("db.fallback.h2", "true");
        if ("true".equalsIgnoreCase(fallbackEnabled)) {
            try {
                String h2Url = props.getProperty("db.h2.url", "jdbc:h2:mem:courierflow;DB_CLOSE_DELAY=-1;MODE=MySQL");
                String h2User = props.getProperty("db.h2.user", "sa");
                String h2Pass = props.getProperty("db.h2.password", "");
                Class.forName(props.getProperty("db.h2.driver", "org.h2.Driver"));
                this.connection = DriverManager.getConnection(h2Url, h2User, h2Pass);
                this.databaseType = "H2 (In-Memory Fallback)";
                System.out.println("[DatabaseManager] Active database: H2 in-memory mode.");
                initH2Schema();
            } catch (Exception ex) {
                System.err.println("[DatabaseManager] Fatal: Failed to initialize H2 fallback: " + ex.getMessage());
            }
        }
    }

    private void initH2Schema() {
        try {
            InputStream schemaStream = getClass().getClassLoader().getResourceAsStream("database/schema.sql");
            if (schemaStream == null) {
                // Look relative to root if running in dev mode
                java.io.File file = new java.io.File("database/schema.sql");
                if (file.exists()) {
                    schemaStream = new java.io.FileInputStream(file);
                }
            }

            if (schemaStream != null) {
                String sql = new BufferedReader(new InputStreamReader(schemaStream, StandardCharsets.UTF_8))
                        .lines().collect(Collectors.joining("\n"));
                try (Statement stmt = connection.createStatement()) {
                    for (String statement : sql.split(";")) {
                        String trimmed = statement.trim();
                        if (!trimmed.isEmpty()) {
                            try {
                                stmt.execute(trimmed);
                            } catch (SQLException sqle) {
                                // Ignore duplicate key errors on seed insertion
                            }
                        }
                    }
                }
                System.out.println("[DatabaseManager] Schema and seed data successfully initialized in H2.");
            }
        } catch (Exception e) {
            System.err.println("[DatabaseManager] Note on schema initialization: " + e.getMessage());
        }
    }

    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                initializeConnection();
            }
        } catch (SQLException e) {
            initializeConnection();
        }
        return connection;
    }

    public String getDatabaseType() {
        return databaseType;
    }
}
