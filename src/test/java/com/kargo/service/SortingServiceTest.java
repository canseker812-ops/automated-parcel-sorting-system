package com.kargo.service;

import com.kargo.exception.InvalidParcelException;
import com.kargo.model.City;
import com.kargo.model.Parcel;
import com.kargo.model.RejectedParcel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortingServiceTest {

    private QueueManager queueManager;
    private SortingService service;

    @BeforeEach
    void setUp() {
        queueManager = new QueueManager(3);
        service = new SortingService(queueManager);
    }

    private void registerDefaults(String barcode, String city, double weight) {
        assertTrue(service.registerParcel(barcode, city, weight, 20, 15, 30).isPresent());
    }

    @Test
    @DisplayName("Normal: gecerli koli dogru sehre/kapiya atanir")
    void registerValidParcel() {
        Optional<Parcel> result = service.registerParcel("BRK-100", "İstanbul", 5.5, 20, 15, 30);

        assertTrue(result.isPresent());
        Parcel parcel = result.get();
        assertEquals(1, parcel.getId());
        assertEquals("BRK-100", parcel.getBarcode());
        assertEquals(City.ISTANBUL, parcel.getCity());
        assertEquals("K1", parcel.getCity().getGateId());
        assertEquals("B1", parcel.getCity().getBeltId());
        assertEquals(1, queueManager.size(City.ISTANBUL));
        assertEquals(1, service.getAcceptedCount());
        assertEquals(0, service.getRejectedCount());
    }

    @Test
    @DisplayName("Normal: sehir adi buyuk/kucuk harf ve bosluktan bagimsiz eslesir")
    void cityNameNormalization() {
        assertTrue(service.registerParcel("B-1", "  ankara ", 1, 1, 1, 1).isPresent());
        assertTrue(service.registerParcel("B-2", "IZMIR", 1, 1, 1, 1).isPresent());
        assertTrue(service.registerParcel("B-3", "izmir", 1, 1, 1, 1).isPresent());
        assertEquals(1, queueManager.size(City.ANKARA));
        assertEquals(2, queueManager.size(City.IZMIR));
    }

    @Test
    @DisplayName("Normal: ayni sehirde teslim FIFO sirasindadir")
    void deliverNextFifo() {
        registerDefaults("B-1", "Ankara", 2);
        registerDefaults("B-2", "Ankara", 3);

        Parcel firstOut = service.deliverNext(City.ANKARA);
        Parcel secondOut = service.deliverNext(City.ANKARA);

        assertEquals("B-1", firstOut.getBarcode());
        assertEquals("B-2", secondOut.getBarcode());
        assertEquals(0, queueManager.size(City.ANKARA));
        assertEquals(2, service.getDeliveredCount());
    }

    @Test
    @DisplayName("Sinir: 30 kg agir sayilmaz, 30.01 kg agirdir")
    void heavyThresholdBoundary() {
        Optional<Parcel> boundary = service.registerParcel("B-30", "Bursa", 30.0, 10, 10, 10);
        Optional<Parcel> heavy = service.registerParcel("B-30-1", "Bursa", 30.01, 10, 10, 10);

        assertTrue(boundary.isPresent());
        assertFalse(boundary.get().isHeavy());
        assertTrue(heavy.isPresent());
        assertTrue(heavy.get().isHeavy());
        assertEquals(1, service.getHeavyCount());
    }

    @Test
    @DisplayName("Sinir: kuyruk tam kapasite dolunca sonraki koli reddedilir")
    void queueFullRejection() {
        registerDefaults("B-1", "Antalya", 2);
        registerDefaults("B-2", "Antalya", 2);
        registerDefaults("B-3", "Antalya", 2);

        Optional<Parcel> overflow = service.registerParcel("B-4", "Antalya", 2, 20, 15, 30);

        assertTrue(overflow.isEmpty());
        assertEquals(3, queueManager.size(City.ANTALYA));
        assertEquals(3, service.getAcceptedCount());
        assertEquals(1, service.getRejectedCount());
        assertTrue(service.getLastRejection().orElseThrow(IllegalStateException::new)
                .reason().contains("dolu"));
        assertEquals(0, queueManager.size(City.ISTANBUL));
    }

    @Test
    @DisplayName("Hatali: bos veya null barkod reddedilir")
    void blankBarcode() {
        assertTrue(service.registerParcel("", "Ankara", 1, 1, 1, 1).isEmpty());
        assertTrue(service.registerParcel("   ", "Ankara", 1, 1, 1, 1).isEmpty());
        assertTrue(service.registerParcel(null, "Ankara", 1, 1, 1, 1).isEmpty());

        assertEquals(0, service.getAcceptedCount());
        assertEquals(3, service.getRejectedCount());
        assertEquals(0, queueManager.totalInQueue());
    }

    @Test
    @DisplayName("Hatali: ayni barkod ikinci kez kabul edilmez")
    void duplicateBarcode() {
        registerDefaults("B-DUP", "Ankara", 2);

        Optional<Parcel> duplicate = service.registerParcel("B-DUP", "Izmir", 2, 20, 15, 30);

        assertTrue(duplicate.isEmpty());
        assertEquals(1, service.getAcceptedCount());
        assertEquals(1, service.getRejectedCount());
        assertTrue(service.getLastRejection().orElseThrow(IllegalStateException::new)
                .reason().contains("zaten kayitli"));
        assertEquals(0, queueManager.size(City.IZMIR));
    }

    @Test
    @DisplayName("Hatali: bilinmeyen veya bos sehir reddedilir")
    void unknownCity() {
        assertTrue(service.registerParcel("B-1", "Van", 1, 1, 1, 1).isEmpty());
        assertTrue(service.registerParcel("B-2", "", 1, 1, 1, 1).isEmpty());
        assertTrue(service.registerParcel("B-3", null, 1, 1, 1, 1).isEmpty());

        assertEquals(0, service.getAcceptedCount());
        assertEquals(3, service.getRejectedCount());
        assertEquals(0, queueManager.totalInQueue());
    }

    @Test
    @DisplayName("Hatali: sifir, negatif ve NaN agirlik/boyut reddedilir")
    void invalidMeasures() {
        assertTrue(service.registerParcel("B-1", "Ankara", 0, 10, 10, 10).isEmpty());
        assertTrue(service.registerParcel("B-2", "Ankara", -1, 10, 10, 10).isEmpty());
        assertTrue(service.registerParcel("B-3", "Ankara", 5, 0, 10, 10).isEmpty());
        assertTrue(service.registerParcel("B-4", "Ankara", 5, 10, -2, 10).isEmpty());
        assertTrue(service.registerParcel("B-5", "Ankara", 5, 10, 10, Double.NaN).isEmpty());
        assertTrue(service.registerParcel("B-6", "Ankara", Double.POSITIVE_INFINITY, 10, 10, 10).isEmpty());

        assertEquals(0, service.getAcceptedCount());
        assertEquals(6, service.getRejectedCount());
        assertEquals(0, queueManager.totalInQueue());
    }

    @Test
    @DisplayName("Hatali: bos kuyruktan teslim ve null sehir hata verir")
    void deliverErrors() {
        assertThrows(InvalidParcelException.class, () -> service.deliverNext(City.ANKARA));
        assertThrows(InvalidParcelException.class, () -> service.deliverNext(null));
    }

    @Test
    @DisplayName("Hatali: null QueueManager ile servis olusturulamaz")
    void nullQueueManager() {
        assertThrows(InvalidParcelException.class, () -> new SortingService(null));
    }

    @Test
    @DisplayName("Rapor ozet sayilari ve red gerekcelerini icerir")
    void reportContent() {
        registerDefaults("B-1", "Ankara", 31);
        service.registerParcel("B-2", "Van", 1, 1, 1, 1);
        service.deliverNext(City.ANKARA);

        String report = service.generateReport();

        assertTrue(report.contains("Ayristirilan (kabul): 1"));
        assertTrue(report.contains("Teslim edilen: 1"));
        assertTrue(report.contains("Hatali/reddedilen: 1"));
        assertTrue(report.contains("Agir koli"));
        assertTrue(report.contains("K2 / B2 Ankara: 0 / 3"));
        assertTrue(report.contains("Van"));
        RejectedParcel last = service.getLastRejection().orElseThrow(IllegalStateException::new);
        assertEquals("B-2", last.barcode());
    }
}
