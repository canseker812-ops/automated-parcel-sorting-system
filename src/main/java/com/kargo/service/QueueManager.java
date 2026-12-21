package com.kargo.service;

import com.kargo.exception.InvalidParcelException;
import com.kargo.model.City;
import com.kargo.model.Parcel;
import com.kargo.model.SortingGate;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class QueueManager {
    public static final int DEFAULT_CAPACITY = 10;

    private final Map<City, SortingGate> gates = new EnumMap<>(City.class);
    private final int capacityPerGate;

    public QueueManager() {
        this(DEFAULT_CAPACITY);
    }

    public QueueManager(int capacityPerGate) {
        if (capacityPerGate <= 0) {
            throw new InvalidParcelException("Kuyruk kapasitesi pozitif olmali");
        }
        this.capacityPerGate = capacityPerGate;
        for (City city : City.values()) {
            gates.put(city, new SortingGate(city.getGateId(), city.getBeltId(), capacityPerGate));
        }
    }

    public void enqueue(City city, Parcel parcel) {
        requireCity(city);
        gates.get(city).enqueue(parcel);
    }

    public Parcel dequeue(City city) {
        requireCity(city);
        return gates.get(city).dequeue();
    }

    public int size(City city) {
        requireCity(city);
        return gates.get(city).size();
    }

    public SortingGate getGate(City city) {
        requireCity(city);
        return gates.get(city);
    }

    public Optional<Parcel> peekNext(City city) {
        requireCity(city);
        return gates.get(city).peek();
    }

    public void reset() {
        for (SortingGate gate : gates.values()) {
            gate.clear();
        }
    }

    public int getCapacityPerGate() {
        return capacityPerGate;
    }

    public int totalInQueue() {
        int total = 0;
        for (SortingGate gate : gates.values()) {
            total += gate.size();
        }
        return total;
    }

    private static void requireCity(City city) {
        if (city == null) {
            throw new InvalidParcelException("Sehir bos olamaz");
        }
    }
}
