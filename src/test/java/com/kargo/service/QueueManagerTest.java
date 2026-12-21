package com.kargo.service;

import com.kargo.exception.InvalidParcelException;
import com.kargo.model.City;
import com.kargo.model.Parcel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueueManagerTest {

    private Parcel first;
    private Parcel second;

    @BeforeEach
    void setUp() {
        first = new Parcel(1, "BRK-001", City.ISTANBUL, 2.5, 20, 15, 30);
        second = new Parcel(2, "BRK-002", City.ISTANBUL, 4.0, 25, 20, 35);
    }

    @Test
    @DisplayName("Varsayilan kapasite 10 ve her sehir icin kapi/bant atanir")
    void defaultCapacityAndGates() {
        QueueManager manager = new QueueManager();
        assertEquals(10, manager.getCapacityPerGate());
        for (City city : City.values()) {
            assertEquals(city.getGateId(), manager.getGate(city).getGateId());
            assertEquals(city.getBeltId(), manager.getGate(city).getBeltId());
            assertEquals(0, manager.size(city));
        }
    }

    @Test
    @DisplayName("Kuyruk FIFO sirasiyla calisir")
    void fifoOrder() {
        QueueManager manager = new QueueManager();
        manager.enqueue(City.ISTANBUL, first);
        manager.enqueue(City.ISTANBUL, second);
        assertEquals(2, manager.size(City.ISTANBUL));
        assertSame(first, manager.dequeue(City.ISTANBUL));
        assertSame(second, manager.dequeue(City.ISTANBUL));
        assertTrue(manager.getGate(City.ISTANBUL).isEmpty());
    }

    @Test
    @DisplayName("Kapilar birbirinden bagimsiz kuyruk tutar")
    void gatesAreIndependent() {
        QueueManager manager = new QueueManager();
        manager.enqueue(City.ISTANBUL, first);
        assertEquals(1, manager.size(City.ISTANBUL));
        assertEquals(0, manager.size(City.ANKARA));
        assertEquals(1, manager.totalInQueue());
    }

    @Test
    @DisplayName("Tam kapasite ve kapasite asimi")
    void capacityBoundary() {
        QueueManager manager = new QueueManager(2);
        manager.enqueue(City.ANKARA, first);
        manager.enqueue(City.ANKARA, second);
        assertTrue(manager.getGate(City.ANKARA).isFull());
        InvalidParcelException ex = assertThrows(InvalidParcelException.class,
                () -> manager.enqueue(City.ANKARA, first));
        assertTrue(ex.getMessage().contains("dolu"));
        assertEquals(2, manager.size(City.ANKARA));
    }

    @Test
    @DisplayName("Kapasite 1 sinir degeri")
    void capacityOne() {
        QueueManager manager = new QueueManager(1);
        manager.enqueue(City.BURSA, first);
        assertThrows(InvalidParcelException.class, () -> manager.enqueue(City.BURSA, second));
        assertEquals(1, manager.size(City.BURSA));
    }

    @Test
    @DisplayName("Bos kuyruktan cekme hata verir")
    void dequeueEmptyThrows() {
        QueueManager manager = new QueueManager();
        InvalidParcelException ex = assertThrows(InvalidParcelException.class,
                () -> manager.dequeue(City.IZMIR));
        assertTrue(ex.getMessage().contains("bos"));
    }

    @Test
    @DisplayName("Gecersiz kapasite ile olusturma hata verir")
    void invalidCapacity() {
        assertThrows(InvalidParcelException.class, () -> new QueueManager(0));
        assertThrows(InvalidParcelException.class, () -> new QueueManager(-5));
    }

    @Test
    @DisplayName("Null sehir ve null koli reddedilir")
    void nullArguments() {
        QueueManager manager = new QueueManager();
        assertThrows(InvalidParcelException.class, () -> manager.enqueue(null, first));
        assertThrows(InvalidParcelException.class, () -> manager.enqueue(City.ISTANBUL, null));
        assertThrows(InvalidParcelException.class, () -> manager.dequeue(null));
        assertThrows(InvalidParcelException.class, () -> manager.size(null));
        assertThrows(InvalidParcelException.class, () -> manager.getGate(null));
    }
}
