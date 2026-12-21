package com.kargo.model;

import java.util.Locale;
import java.util.Optional;

public enum City {
    ISTANBUL("İstanbul", "K1", "B1"),
    ANKARA("Ankara", "K2", "B2"),
    IZMIR("İzmir", "K3", "B3"),
    BURSA("Bursa", "K4", "B4"),
    ANTALYA("Antalya", "K5", "B5");

    private final String displayName;
    private final String gateId;
    private final String beltId;

    City(String displayName, String gateId, String beltId) {
        this.displayName = displayName;
        this.gateId = gateId;
        this.beltId = beltId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getGateId() {
        return gateId;
    }

    public String getBeltId() {
        return beltId;
    }

    public static Optional<City> fromName(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        String normalized = normalize(name);
        for (City city : values()) {
            if (normalize(city.displayName).equals(normalized)) {
                return Optional.of(city);
            }
        }
        return Optional.empty();
    }

    private static String normalize(String text) {
        return text.trim()
                .replace('İ', 'i')
                .replace('I', 'i')
                .replace('ı', 'i')
                .toLowerCase(Locale.ROOT);
    }
}
