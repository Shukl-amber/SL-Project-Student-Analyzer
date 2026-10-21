package com.courierflow.patterns;

import com.courierflow.patterns.observer.ShipmentObserver;
import com.courierflow.patterns.observer.ShipmentStatusSubject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class ObserverTest {

    @Test
    @DisplayName("Observer: Attached observers receive status transition notifications")
    void testObserversReceiveNotifications() {
        ShipmentStatusSubject subject = new ShipmentStatusSubject();
        AtomicInteger eventCount = new AtomicInteger(0);
        AtomicBoolean updatedCorrectly = new AtomicBoolean(false);

        ShipmentObserver testObserver = new ShipmentObserver() {
            @Override
            public void update(int shipmentId, String oldStatus, String newStatus, int changedByUserId) {
                eventCount.incrementAndGet();
                if (shipmentId == 100 && "CREATED".equals(oldStatus) && "PAYMENT_PENDING".equals(newStatus)) {
                    updatedCorrectly.set(true);
                }
            }

            @Override
            public String getObserverName() {
                return "TestMockObserver";
            }
        };

        subject.attach(testObserver);
        assertEquals(1, subject.getObservers().size());

        subject.notifyObservers(100, "CREATED", "PAYMENT_PENDING", 1);
        assertEquals(1, eventCount.get());
        assertTrue(updatedCorrectly.get());
    }

    @Test
    @DisplayName("Observer: Detached observer stops receiving notifications")
    void testDetachedObserverDoesNotReceiveNotification() {
        ShipmentStatusSubject subject = new ShipmentStatusSubject();
        AtomicInteger count = new AtomicInteger(0);

        ShipmentObserver obs = new ShipmentObserver() {
            @Override
            public void update(int shipmentId, String oldStatus, String newStatus, int changedByUserId) {
                count.incrementAndGet();
            }

            @Override
            public String getObserverName() {
                return "DetachableObserver";
            }
        };

        subject.attach(obs);
        subject.notifyObservers(1, "A", "B", 1);
        assertEquals(1, count.get());

        subject.detach(obs);
        subject.notifyObservers(1, "B", "C", 1);
        assertEquals(1, count.get(), "Detached observer count must not increase after detach");
    }
}
