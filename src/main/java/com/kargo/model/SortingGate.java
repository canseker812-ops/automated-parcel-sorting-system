package com.kargo.model;

import com.kargo.exception.InvalidParcelException;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

public class SortingGate {
    private final String gateId;
    private final String beltId;
    private final int capacity;
    private final Deque<Parcel> queue = new ArrayDeque<>();

    public SortingGate(String gateId, String beltId, int capacity) {
        if (gateId == null || gateId.isBlank()) {
            throw new InvalidParcelException("Kapi kimligi bos olamaz");
        }
        if (beltId == null || beltId.isBlank()) {
            throw new InvalidParcelException("Bant kimligi bos olamaz");
        }
        if (capacity <= 0) {
            throw new InvalidParcelException("Kuyruk kapasitesi pozitif olmali");
        }
        this.gateId = gateId;
        this.beltId = beltId;
        this.capacity = capacity;
    }

    public void enqueue(Parcel parcel) {
        if (parcel == null) {
            throw new InvalidParcelException("Koli bos olamaz");
        }
        if (isFull()) {
            throw new InvalidParcelException(gateId + " kapisinin kuyrugu dolu");
        }
        queue.addLast(parcel);
    }

    public Parcel dequeue() {
        if (queue.isEmpty()) {
            throw new InvalidParcelException(gateId + " kapisinin kuyrugu bos");
        }
        return queue.removeFirst();
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public boolean isFull() {
        return queue.size() >= capacity;
    }

    public Optional<Parcel> peek() {
        return Optional.ofNullable(queue.peekFirst());
    }

    public void clear() {
        queue.clear();
    }

    public String getGateId() {
        return gateId;
    }

    public String getBeltId() {
        return beltId;
    }

    public int getCapacity() {
        return capacity;
    }
}
