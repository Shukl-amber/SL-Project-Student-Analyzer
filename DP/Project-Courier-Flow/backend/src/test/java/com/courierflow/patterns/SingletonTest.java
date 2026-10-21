package com.courierflow.patterns;

import com.courierflow.patterns.singleton.DatabaseManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SingletonTest {

    @Test
    @DisplayName("Singleton: DatabaseManager returns identical reference on multiple calls")
    void testSingletonReturnsSameInstance() {
        DatabaseManager instance1 = DatabaseManager.getInstance();
        DatabaseManager instance2 = DatabaseManager.getInstance();

        assertNotNull(instance1, "Instance 1 must not be null");
        assertNotNull(instance2, "Instance 2 must not be null");
        assertSame(instance1, instance2, "Both instances must reference the exact same memory address (db1 == db2)");
    }

    @Test
    @DisplayName("Singleton: Connection object is active and accessible")
    void testConnectionAccessible() {
        DatabaseManager db = DatabaseManager.getInstance();
        assertNotNull(db.getConnection(), "Database connection must be established");
        assertNotNull(db.getDatabaseType(), "Database type must be detected");
    }
}
